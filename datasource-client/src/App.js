import logo from './logo.svg';
import './App.css';
import axios from 'axios';
import React, { useState, useEffect } from 'react';



function App() {
  const [form, setForm] = useState({
    graphAddr: '',
    user: '',
    passwd: '',
    schema: '',
    graphName: '',
    preHooks: [],
  });

  const validateForm = () => {
    const { graphAddr, user, passwd, graphName } = form;
    if (!graphAddr.trim()) {
      setNebulaMsg('graphAddr 为必填项');
      return false;
    }
    if (!user.trim()) {
      setNebulaMsg('user 为必填项');
      return false;
    }
    if (!passwd.trim()) {
      setNebulaMsg('password 为必填项');
      return false;
    }
    if (!graphName.trim()) {
      setNebulaMsg('graphName 为必填项');
      return false;
    }
    // 清空之前可能残留的提示
    setNebulaMsg('');
    return true;
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm(f => ({ ...f, [name]: value}));
  };

  const handleHookChange = (index, value) => {
    setForm(f => {
        const hooks = [...f.preHooks];
        hooks[index] = value;
        return { ...f, preHooks: hooks};
    });
  };

  // 新增hook 输入框
  const addHook = () => {
    setForm(f => ({ ...f, preHooks: [...f.preHooks, ''] }));
  };

  // 删除某个hook
  const removeHook = (index) => {
    setForm(f => {
        const hooks = f.preHooks.filter((_,i) => i !== index);
        return { ...f, preHooks: hooks };
    });
  };

  // 最终提交
   const handleSubmit = () => {
      if(!validateForm()){
        return;
      }
      setNebulaMsg('请求中...');
      axios.post('/api/datasource/setNebulaConfig', form)
        .then(resp => {
          const data = resp.data;
          if (data.code === 0) {
            setNebulaMsg('Nebula 配置成功，可继续后续操作');
            // 拉一次节点和边类型
            fetchTypes();
          } else {
            setNebulaMsg(data.msg || '配置失败');
          }
        })
        .catch(err => setNebulaMsg(err.message));
    };

  // 1. nebula config form
  const [nebula, setNebula] = useState({
    graphAddr: '',
    user: '',
    passwd: '',
    graphName: '',
    schema: '',
    ddl: [], // 可选
  });
  const [nebulaMsg, setNebulaMsg] = useState('');

  // 2. types
  const [nodeTypes, setNodeTypes] = useState([]);
  const [edgeTypes, setEdgeTypes] = useState([]);

  // 3. data source types
  const [dsTypes, setDsTypes] = useState([]);
  const [selectedDsType, setSelectedDsType] = useState('');
  // 根据类型拉的参数
  const [dsParams, setDsParams] = useState({});

  // 4. 获取列
  const [columns, setColumns] = useState([]);
  const [connParams, setConnParams] = useState({});

  // 5. 构造 sourceConfigs
  const [sourceConfigs, setSourceConfigs] = useState([]);
  // 简化版：一次只做一个 sourceConfig
  const [curSource, setCurSource] = useState({
    type: '',
    format: '',
    path: '',
    header: false,
    separator: ',',
    readParallel: 1,
    nodetypes: [],
    edgetypes: []
  });

  // 6. 最终 configRequest
  const [configRequest, setConfigRequest] = useState({
    errorPath: '',
    maxErrorRecords: 10000,
    checkpointPath: '',
    resume: false,
    sourceConfigs: []
  });
  const [generatedCfg, setGeneratedCfg] = useState('');

  // 初始化 data source types
  useEffect(() => {
    axios.get('/api/datasource/types')
      .then(resp => setDsTypes(resp.data))
      .catch(err => console.error(err));
  }, []);

  // 1. 提交 nebula config
  const submitNebula = () => {
    setNebulaMsg('请求中...');
    axios.post('/api/datasource/setNebulaConfig', nebula)
      .then(resp => {
        const data = resp.data;
        if (data.code === 0) {
          setNebulaMsg('Nebula 配置成功，请继续配置');
          // 拉一次节点和边类型
          fetchTypes();
        } else {
          setNebulaMsg(data.msg || '配置失败');
        }
      })
      .catch(err => setNebulaMsg(err.message));
  };

  const fetchTypes = () => {
    if (!form.graphAddr) return;
    axios.get('/api/datasource/getNodeTypes', {
      params: {
        graphAddr: form.graphAddr,
        user: form.user,
        password: form.passwd,
        graph: form.graphName
      }
    }).then(r => setNodeTypes(r.data.types || []))
      .catch(() => setNodeTypes([]));

    axios.get('/api/datasource/getEdgeTypes', {
      params: {
        graphAddr: form.graphAddr,
        user: form.user,
        password: form.passwd,
        graph: form.graphName
      }
    }).then(r => setEdgeTypes(r.data.types || []))
      .catch(() => setEdgeTypes([]));
  };

  // 3. 选中 data source 类型，拉参数模板
  const onSelectDsType = (t) => {
    setSelectedDsType(t);
    axios.get('/api/datasource/getSourceParams', { params: { type: t } })
      .then(r => {
        const p = {};
        (r.data.params || []).forEach(k => p[k] = '');
        setDsParams(p);
      })
      .catch(() => setDsParams({}));
  };

  // 4. 根据连接参数拿列
  const fetchColumns = () => {
    axios.post('/api/datasource/columns', connParams)
      .then(r => {
        if (r.data.code === 0) {
          setColumns(r.data.columns || []);
        } else {
          alert('获取列失败：' + r.data.msg);
        }
      })
      .catch(e => alert(e.message));
  };

  // 5. 添加当前 sourceConfig 到列表
  const addSourceConfig = () => {
    setSourceConfigs(sc => [...sc, { ...curSource }]);
    // 清空 current
    setCurSource({
      type: '',
      format: '',
      path: '',
      header: false,
      separator: ',',
      readParallel: 1,
      nodetypes: [],
      edgetypes: []
    });
  };

  // 6. 生成最终配置
  const generateConfig = () => {
    const req = {
      ...configRequest,
      sourceConfigs
    };
    axios.post('/api/datasource/generate-config', req)
      .then(r => {
        if (r.data.code === 0) {
          setGeneratedCfg(r.data.config)
          }
        })
  }

return (
    <div style={{
      maxWidth: 600, margin: '20px auto', padding: 20,
      border: '1px solid #ddd', borderRadius: 4
    }}>
      <h2>Graph 配置</h2>

      <div style={{ marginBottom: 12 }}>
        <label>graphAddr：
          <input
            type="text"
            name="graphAddr"
            value={form.graphAddr}
            onChange={handleChange}
            style={{ width: '100%' }}
          />
        </label>
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>user：
          <input
            type="text"
            name="user"
            value={form.user}
            onChange={handleChange}
            style={{ width: '100%' }}
          />
        </label>
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>password：
          <input
            type="text"
            name="passwd"
            value={form.passwd}
            onChange={handleChange}
            style={{ width: '100%' }}
          />
        </label>
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>schema：
          <input
            type="text"
            name="schema"
            value={form.schema}
            onChange={handleChange}
            style={{ width: '100%' }}
          />
        </label>
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>graphName：
          <input
            type="text"
            name="graphName"
            value={form.graphName}
            onChange={handleChange}
            style={{ width: '100%' }}
          />
        </label>
      </div>

      <div style={{ marginBottom: 12 }}>
        <label>preHooks：</label>
        {form.preHooks.map((hook, idx) => (
          <div key={idx} style={{ display: 'flex', marginBottom: 4 }}>
            <input
              type="text"
              value={hook}
              onChange={e => handleHookChange(idx, e.target.value)}
              style={{ flex: 1 }}
            />
            <button
              type="button"
              onClick={() => removeHook(idx)}
              style={{ marginLeft: 8 }}
            >
              删除
            </button>
          </div>
        ))}
        <button type="button" onClick={addHook}>
          新增 preHook
        </button>
      </div>

      <div style={{ textAlign: 'center', marginTop: 20 }}>
        <button onClick={handleSubmit} disabled={!form.graphAddr.trim() || !form.user.trim() || !form.passwd.trim() || !form.graphName.trim()} style={{padding: '6px 16px', fontSize: 16}}>提交</button>
        <p style={{ marginTop: 12 }}>{nebulaMsg}</p>
    </div>
  </div>
  );
}

export default App;
