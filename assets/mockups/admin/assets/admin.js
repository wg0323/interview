const qs = (selector, root = document) => root.querySelector(selector);
const qsa = (selector, root = document) => Array.from(root.querySelectorAll(selector));

const NAV_GROUPS = [
  {
    title: '内容管理',
    items: [
      { page: 'questions', label: '题目管理', icon: 'M4 5h16M4 12h16M4 19h10' },
      { page: 'categories', label: '分类管理', icon: 'M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z' },
      { page: 'experiences', label: '面经审核', badge: 12, icon: 'M6 3h9l4 4v14H6zM15 3v5h4' },
      { page: 'comments', label: '评论 / 纠错', badge: 7, icon: 'M4 5h16v10H9l-5 4z' }
    ]
  },
  {
    title: '社区治理',
    items: [
      { page: 'reports', label: '举报处理', badge: 3, icon: 'M5 21V4m0 0h12l-2 4 2 4H5' },
      { page: 'users', label: '用户管理', icon: 'M8 11a3 3 0 1 0 0-6 3 3 0 0 0 0 6zm8 0a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM3 20a5 5 0 0 1 10 0m-2 0a5 5 0 0 1 10 0' }
    ]
  },
  {
    title: '系统',
    items: [
      { page: 'import', label: '题库导入', icon: 'M12 16V4m0 0L7 9m5-5 5 5M4 20h16' },
      { page: 'settings', label: '系统设置', icon: 'M4 6h16M4 12h16M4 18h16M9 6v0M15 12v0M7 18v0' }
    ]
  }
];

const icon = (path) => (
  '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" ' +
  'stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="' + path + '"/></svg>'
);

let toastTimer = 0;

const showToast = (message) => {
  const toast = qs('#toast');
  if (!toast) {
    return;
  }
  toast.textContent = message;
  toast.classList.add('is-show');
  window.clearTimeout(toastTimer);
  toastTimer = window.setTimeout(() => {
    toast.classList.remove('is-show');
  }, 1800);
};

const findNavItem = (page) => {
  for (const group of NAV_GROUPS) {
    const hit = group.items.find((item) => item.page === page);
    if (hit) {
      return hit;
    }
  }
  return null;
};

const renderShell = () => {
  const page = document.body.dataset.page;
  const title = document.body.dataset.title || (findNavItem(page) || {}).label || '管理后台';
  const sidebar = qs('#sidebar');
  if (sidebar) {
    const groups = NAV_GROUPS.map((group) => {
      const items = group.items.map((item) => {
        const active = item.page === page ? ' is-active' : '';
        const badge = item.badge ? '<em class="nav-badge">' + item.badge + '</em>' : '';
        return (
          '<a class="nav-item' + active + '" href="' + item.page + '.html">' +
          icon(item.icon) + '<span>' + item.label + '</span>' + badge + '</a>'
        );
      }).join('');
      return (
        '<div class="nav-group"><div class="nav-group-title">' + group.title + '</div>' +
        items + '</div>'
      );
    }).join('');

    sidebar.innerHTML =
      '<div class="brand"><span class="brand-mark">JV</span><div>' +
      '<div class="brand-name">Java 面试题库</div>' +
      '<div class="brand-sub">ADMIN CONSOLE</div></div></div>' +
      '<nav class="nav" aria-label="后台导航">' + groups + '</nav>' +
      '<div class="sidebar-foot">MVP · 单管理员 · v0.3</div>';
  }

  const topbar = qs('#topbar');
  if (topbar) {
    topbar.innerHTML =
      '<div class="crumb"><span>后台</span><span>/</span><strong>' + title + '</strong></div>' +
      '<div class="topbar-right">' +
      '<label class="state-switch">演示状态' +
      '<select data-state-switch aria-label="切换页面状态">' +
      '<option value="default">默认</option>' +
      '<option value="loading">加载中</option>' +
      '<option value="empty">空数据</option>' +
      '<option value="error">加载失败</option>' +
      '</select></label>' +
      '<a class="btn btn-sm" href="../index.html" target="_blank" rel="noopener">小程序原型</a>' +
      '<div class="admin-user"><span class="admin-avatar">管</span><span>admin</span></div>' +
      '</div>';
  }

  document.title = title + ' · Java 面试题库后台';
};

const ensureStates = () => {
  qsa('.data-area').forEach((area) => {
    if (qs('.state-panel', area)) {
      return;
    }
    const panels = document.createElement('div');
    panels.innerHTML =
      '<div class="state-panel state-loading"><div class="state-title">正在加载</div>' +
      '<div class="skeleton"><div class="skeleton-row"></div><div class="skeleton-row"></div>' +
      '<div class="skeleton-row"></div><div class="skeleton-row"></div></div></div>' +
      '<div class="state-panel state-empty"><div class="state-icon">◻</div>' +
      '<div class="state-title">暂无数据</div>' +
      '<div class="state-desc">调整筛选条件或稍后再试</div></div>' +
      '<div class="state-panel state-error"><div class="state-icon">!</div>' +
      '<div class="state-title">加载失败</div>' +
      '<div class="state-desc">接口返回 500，请重试</div>' +
      '<button class="btn btn-sm" type="button" data-toast="已重新请求（演示）">重新加载</button></div>';
    while (panels.firstChild) {
      area.appendChild(panels.firstChild);
    }
  });
};

const openDrawer = (id) => {
  const drawer = document.getElementById(id);
  if (!drawer) {
    return;
  }
  drawer.classList.add('is-open');
  const backdrop = qs('#backdrop');
  if (backdrop) {
    backdrop.classList.add('is-open');
  }
};

const closeDrawers = () => {
  qsa('.drawer.is-open').forEach((drawer) => drawer.classList.remove('is-open'));
  const backdrop = qs('#backdrop');
  if (backdrop) {
    backdrop.classList.remove('is-open');
  }
};

const openModal = (id) => {
  const modal = document.getElementById(id);
  if (modal) {
    modal.classList.add('is-open');
  }
};

const closeModal = (modal) => {
  modal.classList.remove('is-open');
};

const bindTabs = () => {
  qsa('[data-tabs]').forEach((group) => {
    const scope = group.closest('.card') || document;
    const tabs = qsa('[data-tab]', group);
    tabs.forEach((tab) => {
      tab.addEventListener('click', () => {
        tabs.forEach((item) => item.classList.toggle('is-active', item === tab));
        qsa('[data-panel]', scope).forEach((panel) => {
          panel.hidden = panel.dataset.panel !== tab.dataset.tab;
        });
      });
    });
  });
};

const bindMdSwitch = () => {
  qsa('[data-md-view]').forEach((button) => {
    button.addEventListener('click', () => {
      const editor = qs('.md-editor', button.closest('.md-tabs').parentElement);
      if (!editor) {
        return;
      }
      qsa('[data-md-view]', button.parentElement).forEach((item) => {
        item.classList.toggle('is-active', item === button);
      });
      editor.dataset.view = button.dataset.mdView;
    });
  });
};

const bindUploads = () => {
  qsa('[data-upload]').forEach((zone) => {
    zone.addEventListener('click', () => {
      const preview = qs('[data-upload-preview]');
      if (preview) {
        preview.hidden = false;
      }
      showToast('已选择文件（演示）');
    });
  });
};

document.addEventListener('DOMContentLoaded', () => {
  renderShell();
  ensureStates();

  qsa('[data-state-switch]').forEach((select) => {
    select.addEventListener('change', () => {
      if (select.value === 'default') {
        delete document.body.dataset.state;
      } else {
        document.body.dataset.state = select.value;
      }
    });
  });

  qsa('[data-drawer]').forEach((trigger) => {
    trigger.addEventListener('click', () => openDrawer(trigger.dataset.drawer));
  });

  qsa('[data-drawer-close]').forEach((trigger) => {
    trigger.addEventListener('click', closeDrawers);
  });

  const backdrop = qs('#backdrop');
  if (backdrop) {
    backdrop.addEventListener('click', closeDrawers);
  }

  qsa('[data-modal]').forEach((trigger) => {
    trigger.addEventListener('click', () => openModal(trigger.dataset.modal));
  });

  qsa('[data-modal-close]').forEach((trigger) => {
    trigger.addEventListener('click', () => {
      const modal = trigger.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
    });
  });

  qsa('.modal').forEach((modal) => {
    modal.addEventListener('click', (event) => {
      if (event.target === modal) {
        closeModal(modal);
      }
    });
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') {
      closeDrawers();
      qsa('.modal.is-open').forEach((modal) => closeModal(modal));
    }
  });

  qsa('[data-toast]').forEach((trigger) => {
    trigger.addEventListener('click', () => showToast(trigger.dataset.toast));
  });

  const loginForm = qs('#login-form');
  if (loginForm) {
    loginForm.addEventListener('submit', (event) => {
      event.preventDefault();
      const password = qs('#login-password');
      const error = qs('#login-error');
      if (password && password.value.length < 6) {
        if (error) {
          error.classList.add('is-show');
        }
        return;
      }
      if (error) {
        error.classList.remove('is-show');
      }
      showToast('登录成功，正在进入后台');
      window.setTimeout(() => {
        window.location.href = 'questions.html';
      }, 500);
    });
  }

  qsa('[data-login-error]').forEach((trigger) => {
    trigger.addEventListener('click', () => {
      const error = qs('#login-error');
      if (error) {
        error.classList.add('is-show');
      }
    });
  });

  const parseButton = qs('[data-import-parse]');
  if (parseButton) {
    parseButton.addEventListener('click', () => {
      const result = qs('#import-result');
      if (result) {
        result.hidden = false;
        result.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
      showToast('解析完成：297 题，2 个错误');
    });
  }

  bindTabs();
  bindMdSwitch();
  bindUploads();
});
