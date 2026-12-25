const state = {
    configs: [],
    registries: [],
    projects: [],
    project: null,
    tasks: [],
    releases: [],
    pollTimer: null,
    logOffset: 0
};

const $ = (id) => document.getElementById(id);

function esc(value) {
    return String(value === null || value === undefined ? '' : value)
        .replace(/[&<>"']/g, (c) => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]));
}

function fmt(value) {
    if (!value) {
        return '-';
    }
    return new Date(value).toLocaleString('zh-CN', {hour12: false});
}

async function api(path, options = {}) {
    const headers = Object.assign({'Content-Type': 'application/json'}, options.headers || {});
    const response = await fetch(path, Object.assign({}, options, {headers}));
    if (response.status === 401) {
        showLogin();
        throw new Error('未登录');
    }
    const text = await response.text();
    let data = null;
    try {
        data = text ? JSON.parse(text) : null;
    } catch (e) {
        data = null;
    }
    if (!response.ok) {
        throw new Error((data && data.message) || ('请求失败：HTTP ' + response.status));
    }
    return data;
}

function toast(message, isError) {
    const box = $('toast');
    box.textContent = message;
    box.className = 'toast' + (isError ? ' error' : '');
    box.hidden = false;
    clearTimeout(box._timer);
    box._timer = setTimeout(() => {
        box.hidden = true;
    }, 4000);
}

/* ---------------- 登录 ---------------- */

function showLogin() {
    stopPolling();
    state.project = null;
    state.tasks = [];
    $('app-view').hidden = true;
    $('login-view').hidden = false;
    $('login-error').hidden = true;
}

async function enterApp() {
    $('login-view').hidden = true;
    $('app-view').hidden = false;
    const me = await api('/api/auth/me');
    $('user-name').textContent = me.username;
    await Promise.all([loadConfigs(), loadRegistries(), loadProjects()]);
}

$('login-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    const username = $('login-username').value.trim();
    const password = $('login-password').value;
    try {
        const me = await api('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({username, password})
        });
        $('login-error').hidden = true;
        $('login-password').value = '';
        $('user-name').textContent = me.username;
        await enterApp();
    } catch (e) {
        const box = $('login-error');
        box.textContent = e.message;
        box.hidden = false;
    }
});

$('logout-btn').addEventListener('click', async () => {
    try {
        await api('/api/auth/logout', {method: 'POST'});
    } catch (e) {
        // 忽略退出异常
    }
    showLogin();
});

/* ---------------- GitLab 配置 ---------------- */

async function loadConfigs() {
    state.configs = await api('/api/gitlab-configs');
    renderConfigs();
}

function renderConfigs() {
    const list = $('configs-list');
    if (!state.configs.length) {
        list.innerHTML = '<p class="muted small">还没有 GitLab 配置</p>';
        return;
    }
    list.innerHTML = state.configs.map((config) => `
        <div class="list-item">
            <div>
                <div class="item-title">${esc(config.name)}</div>
                <div class="muted small">${esc(config.baseUrl)} · ${esc(config.tokenMasked)}</div>
            </div>
            <button class="link danger" data-del-config="${config.id}">删除</button>
        </div>
    `).join('');
    list.querySelectorAll('[data-del-config]').forEach((btn) => {
        btn.addEventListener('click', async () => {
            if (!confirm('确认删除该 GitLab 配置？')) {
                return;
            }
            try {
                await api('/api/gitlab-configs/' + btn.dataset.delConfig, {method: 'DELETE'});
                await loadConfigs();
            } catch (e) {
                toast(e.message, true);
            }
        });
    });
}

$('show-config-form').addEventListener('click', () => {
    $('config-form').hidden = false;
});

$('cancel-config').addEventListener('click', () => {
    $('config-form').hidden = true;
});

$('config-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    try {
        await api('/api/gitlab-configs', {
            method: 'POST',
            body: JSON.stringify({
                name: $('cfg-name').value.trim(),
                baseUrl: $('cfg-base-url').value.trim(),
                token: $('cfg-token').value.trim()
            })
        });
        $('config-form').reset();
        $('config-form').hidden = true;
        await loadConfigs();
        toast('GitLab 配置已保存');
    } catch (e) {
        toast(e.message, true);
    }
});

/* ---------------- 镜像仓库配置 ---------------- */

async function loadRegistries() {
    state.registries = await api('/api/registry-configs');
    renderRegistries();
}

function renderRegistries() {
    const list = $('registries-list');
    if (!state.registries.length) {
        list.innerHTML = '<p class="muted small">还没有镜像仓库配置</p>';
        return;
    }
    list.innerHTML = state.registries.map((registry) => `
        <div class="list-item">
            <div>
                <div class="item-title">${esc(registry.name)}</div>
                <div class="muted small">${esc(registry.url)} · ${esc(registry.username)}</div>
            </div>
            <button class="link danger" data-del-registry="${registry.id}">删除</button>
        </div>
    `).join('');
    list.querySelectorAll('[data-del-registry]').forEach((btn) => {
        btn.addEventListener('click', async () => {
            if (!confirm('确认删除该镜像仓库配置？')) {
                return;
            }
            try {
                await api('/api/registry-configs/' + btn.dataset.delRegistry, {method: 'DELETE'});
                await loadRegistries();
            } catch (e) {
                toast(e.message, true);
            }
        });
    });
}

$('show-registry-form').addEventListener('click', () => {
    $('registry-form').hidden = false;
});

$('cancel-registry').addEventListener('click', () => {
    $('registry-form').hidden = true;
    $('registry-form').reset();
});

$('registry-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    try {
        await api('/api/registry-configs', {
            method: 'POST',
            body: JSON.stringify({
                name: $('reg-name').value.trim(),
                url: $('reg-url').value.trim(),
                username: $('reg-username').value.trim(),
                password: $('reg-password').value
            })
        });
        $('registry-form').reset();
        $('registry-form').hidden = true;
        await loadRegistries();
        toast('镜像仓库配置已保存');
    } catch (e) {
        toast(e.message, true);
    }
});

/* ---------------- 发布项目 ---------------- */

async function loadProjects() {
    state.projects = await api('/api/projects');
    renderProjects();
}

function renderProjects() {
    const list = $('projects-list');
    if (!state.projects.length) {
        list.innerHTML = '<p class="muted small">还没有发布项目</p>';
        return;
    }
    list.innerHTML = state.projects.map((project) => `
        <button class="project-item ${state.project && state.project.id === project.id ? 'active' : ''}"
                data-project="${project.id}">
            <span class="item-title">${esc(project.name)}</span>
            <span class="muted small">${esc(project.projectPath)}</span>
        </button>
    `).join('');
    list.querySelectorAll('[data-project]').forEach((btn) => {
        btn.addEventListener('click', () => openProject(Number(btn.dataset.project)));
    });
}

async function openProject(id) {
    try {
        const project = await api('/api/projects/' + id);
        state.project = project;
        renderProjects();
        $('main-empty').hidden = true;
        $('project-detail').hidden = false;
        renderProject();
        await Promise.all([loadTasks(), loadReleases()]);
    } catch (e) {
        toast(e.message, true);
    }
}

function renderProject() {
    const project = state.project;
    $('pj-title').textContent = project.name;
    $('pj-sub').textContent = `${project.projectPath} · 分支 ${project.defaultBranch} · 构建目录 ${project.buildDir}`;
    $('st-active').textContent = project.activeSlot || '未初始化';
    $('st-blue').textContent = project.tagBlue || '-';
    $('st-green').textContent = project.tagGreen || '-';
    $('st-canary').textContent = (project.canaryPct || 0) + '%';
    $('st-port').textContent = project.edgePort;
    $('st-image').textContent = project.image;
    $('op-ref').value = project.defaultBranch;
}

async function loadTasks() {
    if (!state.project) {
        return;
    }
    state.tasks = await api('/api/tasks?projectId=' + state.project.id);
    renderTasks();
}

function renderTasks() {
    const body = $('tasks-body');
    if (!state.tasks.length) {
        body.innerHTML = '<tr><td colspan="7" class="muted">暂无任务</td></tr>';
        return;
    }
    body.innerHTML = state.tasks.map((task) => `
        <tr data-task="${task.id}" class="clickable">
            <td>${task.id}</td>
            <td>${task.type}</td>
            <td><span class="badge ${task.status}">${task.status}</span></td>
            <td>${esc(task.tag || task.pct !== null && task.pct !== undefined ? (task.tag || (task.pct + '%')) : '-')}</td>
            <td>${esc(task.operator)}</td>
            <td>${fmt(task.startedAt || task.createdAt)}</td>
            <td>${esc(task.message || '')}</td>
        </tr>
    `).join('');
    body.querySelectorAll('[data-task]').forEach((row) => {
        row.addEventListener('click', () => viewTask(Number(row.dataset.task)));
    });
}

async function loadReleases() {
    if (!state.project) {
        return;
    }
    state.releases = await api('/api/projects/' + state.project.id + '/releases');
    renderReleases();
}

function renderReleases() {
    const body = $('releases-body');
    if (!state.releases.length) {
        body.innerHTML = '<tr><td colspan="7" class="muted">暂无发布记录</td></tr>';
        return;
    }
    body.innerHTML = state.releases.map((record) => `
        <tr>
            <td>${esc(record.tag)}</td>
            <td>${esc(record.slot)}</td>
            <td>${esc(record.prevTag || '-')}</td>
            <td><span class="badge ${record.status}">${record.status}</span></td>
            <td>${esc(record.operator)}</td>
            <td>${fmt(record.createdAt)}</td>
            <td>${esc(record.message || '')}</td>
        </tr>
    `).join('');
}

$('delete-project').addEventListener('click', async () => {
    if (!state.project || !confirm('删除项目会同时停止该项目运行中的容器，确认删除？')) {
        return;
    }
    try {
        await api('/api/projects/' + state.project.id, {method: 'DELETE'});
        state.project = null;
        $('project-detail').hidden = true;
        $('main-empty').hidden = false;
        await loadProjects();
        toast('项目已删除');
    } catch (e) {
        toast(e.message, true);
    }
});

/* ---------------- 新建项目 ---------------- */

$('open-project-modal').addEventListener('click', () => {
    if (!state.configs.length) {
        toast('请先添加 GitLab 配置', true);
        return;
    }
    $('pj-config').innerHTML = state.configs
        .map((config) => `<option value="${config.id}">${esc(config.name)}（${esc(config.baseUrl)}）</option>`)
        .join('');
    $('pj-remote').innerHTML = '';
    $('pj-search').value = '';
    $('pj-registry-config').innerHTML = '<option value="">手动填写 / 不推送</option>'
        + state.registries.map((registry) => `<option value="${registry.id}" data-url="${esc(registry.url)}">${esc(registry.name)}（${esc(registry.url)}）</option>`).join('');
    $('pj-registry-config').value = '';
    $('pj-registry').readOnly = false;
    $('project-modal').hidden = false;
});

$('pj-registry-config').addEventListener('change', () => {
    const option = $('pj-registry-config').selectedOptions[0];
    if (option && option.dataset.url) {
        $('pj-registry').value = option.dataset.url;
        $('pj-registry').readOnly = true;
    } else {
        $('pj-registry').readOnly = false;
    }
});

$('pj-cancel').addEventListener('click', () => {
    $('project-modal').hidden = true;
});

$('pj-load').addEventListener('click', async () => {
    const configId = $('pj-config').value;
    if (!configId) {
        return;
    }
    try {
        const projects = await api(`/api/gitlab-configs/${configId}/projects?search=${encodeURIComponent($('pj-search').value.trim())}`);
        $('pj-remote').innerHTML = projects
            .map((p) => `<option value="${p.id}" data-repo="${esc(p.http_url_to_repo)}" data-branch="${esc(p.default_branch || 'main')}" data-path="${esc(p.path_with_namespace)}" data-name="${esc(p.name)}">${esc(p.path_with_namespace)}</option>`)
            .join('');
        fillFromRemote();
        if (!projects.length) {
            toast('没有查询到项目，请检查令牌权限', true);
        }
    } catch (e) {
        toast(e.message, true);
    }
});

function fillFromRemote() {
    const option = $('pj-remote').selectedOptions[0];
    if (!option) {
        return;
    }
    $('pj-repo').value = option.dataset.repo || '';
    $('pj-branch').value = option.dataset.branch || 'main';
    if (!$('pj-name').value) {
        $('pj-name').value = option.dataset.name || '';
    }
    if (!$('pj-image').value) {
        const path = option.dataset.path || '';
        const name = path.split('/').pop().toLowerCase().replace(/[^a-z0-9._-]/g, '-');
        $('pj-image').value = name;
    }
}

$('pj-remote').addEventListener('change', fillFromRemote);

$('pj-save').addEventListener('click', async () => {
    const option = $('pj-remote').selectedOptions[0];
    if (!option) {
        toast('请先加载并选择一个 GitLab 项目', true);
        return;
    }
    const body = {
        name: $('pj-name').value.trim(),
        gitlabConfigId: Number($('pj-config').value),
        gitlabProjectId: Number(option.value),
        projectPath: option.dataset.path,
        repoUrl: $('pj-repo').value.trim(),
        defaultBranch: $('pj-branch').value.trim(),
        buildDir: $('pj-builddir').value.trim(),
        dockerfile: $('pj-dockerfile').value.trim(),
        registry: $('pj-registry').value.trim(),
        registryConfigId: $('pj-registry-config').value ? Number($('pj-registry-config').value) : null,
        imageName: $('pj-image').value.trim(),
        envName: $('pj-env').value.trim(),
        edgePort: Number($('pj-port').value),
        pushImage: $('pj-push').checked,
        smokePath: $('pj-smoke').value.trim()
    };
    try {
        const project = await api('/api/projects', {method: 'POST', body: JSON.stringify(body)});
        $('project-modal').hidden = true;
        $('pj-name').value = '';
        $('pj-image').value = '';
        $('pj-repo').value = '';
        await loadProjects();
        await openProject(project.id);
        toast('项目已创建');
    } catch (e) {
        toast(e.message, true);
    }
});

/* ---------------- 任务与日志 ---------------- */

document.querySelectorAll('[data-action]').forEach((btn) => {
    btn.addEventListener('click', () => submitTask(btn));
});

async function submitTask(btn) {
    if (!state.project) {
        return;
    }
    const type = btn.dataset.action;
    const pctText = $('op-pct').value.trim();
    const payload = {
        type,
        ref: $('op-ref').value.trim() || null,
        tag: $('op-tag').value.trim() || null,
        pct: pctText === '' ? null : Number(pctText),
        canary: btn.dataset.canary === 'true'
    };
    try {
        const task = await api(`/api/projects/${state.project.id}/tasks`, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        setActionsDisabled(true);
        toast('任务已提交：' + type);
        await loadTasks();
        startPolling(task.id);
    } catch (e) {
        toast(e.message, true);
    }
}

function setActionsDisabled(disabled) {
    document.querySelectorAll('[data-action]').forEach((btn) => {
        btn.disabled = disabled;
    });
}

function stopPolling() {
    if (state.pollTimer) {
        clearTimeout(state.pollTimer);
        state.pollTimer = null;
    }
}

function startPolling(taskId) {
    stopPolling();
    state.logOffset = 0;
    $('task-log').textContent = '';
    const tick = async () => {
        try {
            const task = await api('/api/tasks/' + taskId);
            $('task-log-title').textContent = `任务日志 #${task.id} ${task.type}（${task.status}）`;
            const chunk = await api(`/api/tasks/${taskId}/log?offset=${state.logOffset}`);
            if (chunk.content) {
                const panel = $('task-log');
                panel.textContent += chunk.content;
                panel.scrollTop = panel.scrollHeight;
            }
            state.logOffset = chunk.offset;
            if (task.status === 'QUEUED' || task.status === 'RUNNING') {
                state.pollTimer = setTimeout(tick, 1500);
                return;
            }
            setActionsDisabled(false);
            const failed = task.status !== 'SUCCESS';
            toast(failed ? ('任务失败：' + (task.message || '')) : '任务执行成功', failed);
            if (state.project) {
                await openProject(state.project.id);
            }
        } catch (e) {
            setActionsDisabled(false);
            toast(e.message, true);
        }
    };
    tick();
}

async function viewTask(taskId) {
    try {
        const task = await api('/api/tasks/' + taskId);
        if (task.status === 'QUEUED' || task.status === 'RUNNING') {
            setActionsDisabled(true);
            startPolling(taskId);
            return;
        }
        stopPolling();
        const chunk = await api(`/api/tasks/${taskId}/log?offset=0`);
        $('task-log-title').textContent = `任务日志 #${task.id} ${task.type}（${task.status}，退出码 ${task.exitCode === null ? '-' : task.exitCode}）`;
        $('task-log').textContent = chunk.content || '（该任务没有日志）';
        state.logOffset = chunk.offset;
    } catch (e) {
        toast(e.message, true);
    }
}

/* ---------------- 初始化 ---------------- */

(async function init() {
    try {
        await api('/api/auth/me');
        await enterApp();
    } catch (e) {
        showLogin();
    }
})();
