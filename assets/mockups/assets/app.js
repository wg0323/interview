const qs = (selector, root = document) => root.querySelector(selector);
const qsa = (selector, root = document) => Array.from(root.querySelectorAll(selector));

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

const openModal = (id) => {
  const modal = document.getElementById(id);
  if (!modal) {
    return;
  }
  modal.classList.add('is-open');
  document.body.style.overflow = 'hidden';
};

const closeModal = (modal) => {
  modal.classList.remove('is-open');
  document.body.style.overflow = '';
};

const syncChipCount = (group) => {
  const target = group.dataset.countTarget;
  if (!target) {
    return;
  }
  const targetEl = document.getElementById(target);
  if (!targetEl) {
    return;
  }
  const active = qsa('[data-chip].is-active', group).length;
  const total = qsa('[data-chip]', group).length;
  targetEl.textContent = '已选 ' + active + '/' + total;
};

document.addEventListener('DOMContentLoaded', () => {
  qsa('[data-modal-open]').forEach((trigger) => {
    trigger.addEventListener('click', (event) => {
      event.preventDefault();
      openModal(trigger.dataset.modalOpen);
    });
  });

  qsa('[data-modal-close]').forEach((trigger) => {
    trigger.addEventListener('click', () => {
      const modal = trigger.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
    });
  });

  qsa('.modal-overlay').forEach((overlay) => {
    overlay.addEventListener('click', () => {
      const modal = overlay.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
    });
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape') {
      qsa('.modal.is-open').forEach((modal) => {
        closeModal(modal);
      });
    }
  });

  qsa('.md-figure img').forEach((img) => {
    img.addEventListener('click', () => {
      const viewer = qs('#image-viewer-img');
      if (!viewer) {
        return;
      }
      viewer.src = img.currentSrc || img.src;
      viewer.alt = img.alt;
      openModal('image-viewer');
    });
  });

  qsa('[data-tabs]').forEach((group) => {
    const name = group.dataset.tabs;
    const tabs = qsa('[data-tab]', group);
    const panels = qsa('[data-panel-group="' + name + '"]');
    tabs.forEach((tab) => {
      tab.addEventListener('click', () => {
        tabs.forEach((item) => {
          item.classList.toggle('is-active', item === tab);
          item.setAttribute('aria-selected', String(item === tab));
        });
        panels.forEach((panel) => {
          panel.hidden = panel.dataset.panel !== tab.dataset.tab;
        });
      });
    });
  });

  qsa('[data-tab-switch]').forEach((button) => {
    button.addEventListener('click', () => {
      const group = qs('[data-tabs="' + button.dataset.tabsGroup + '"]');
      if (!group) {
        return;
      }
      const target = qs('[data-tab="' + button.dataset.tabSwitch + '"]', group);
      if (target) {
        target.click();
      }
    });
  });

  qsa('[data-chip-group]').forEach((group) => {
    const isMulti = group.dataset.multi === 'true';
    const chips = qsa('[data-chip]', group);
    chips.forEach((chip) => {
      chip.addEventListener('click', () => {
        if (isMulti) {
          chip.classList.toggle('is-active');
        } else {
          chips.forEach((item) => {
            item.classList.toggle('is-active', item === chip);
          });
        }
        chips.forEach((item) => {
          item.setAttribute('aria-pressed', String(item.classList.contains('is-active')));
        });
        syncChipCount(group);
      });
    });
  });

  qsa('[data-chip-action]').forEach((button) => {
    button.addEventListener('click', () => {
      const group = document.getElementById(button.dataset.chipTarget);
      if (!group) {
        return;
      }
      const active = button.dataset.chipAction === 'all';
      qsa('[data-chip]', group).forEach((chip) => {
        chip.classList.toggle('is-active', active);
      });
      syncChipCount(group);
    });
  });

  qsa('[data-count-group]').forEach((group) => {
    const buttons = qsa('[data-count]', group);
    buttons.forEach((button) => {
      button.addEventListener('click', () => {
        buttons.forEach((item) => {
          item.classList.toggle('is-active', item === button);
        });
        const summary = qs('#paper-summary');
        if (summary) {
          summary.textContent = '预计 ' + button.dataset.count + ' 题 · 题单内不重复';
        }
        const link = qs('#generate-link');
        if (link) {
          link.href = 'paper.html?count=' + button.dataset.count;
        }
      });
    });
  });

  qsa('[data-like]').forEach((button) => {
    button.addEventListener('click', () => {
      button.classList.toggle('is-liked');
      button.setAttribute('aria-pressed', String(button.classList.contains('is-liked')));
      const count = qs('.like-count', button);
      if (!count) {
        return;
      }
      const current = Number(count.textContent);
      count.textContent = String(button.classList.contains('is-liked') ? current + 1 : current - 1);
    });
  });

  qsa('[data-copy]').forEach((button) => {
    button.addEventListener('click', () => {
      showToast(button.dataset.copy || '已复制');
    });
  });

  qsa('[data-toast]').forEach((trigger) => {
    trigger.addEventListener('click', () => {
      showToast(trigger.dataset.toast);
    });
  });

  qsa('[data-search-empty]').forEach((button) => {
    button.addEventListener('click', () => {
      const empty = qs('#search-empty');
      const results = qs('#search-results');
      const input = qs('#search-input');
      if (empty) {
        empty.hidden = false;
      }
      if (results) {
        results.hidden = true;
      }
      if (input) {
        input.value = button.dataset.searchEmpty;
      }
      const questionCount = qs('#question-count');
      const experienceCount = qs('#experience-count');
      if (questionCount) {
        questionCount.textContent = '0';
      }
      if (experienceCount) {
        experienceCount.textContent = '0';
      }
    });
  });

  qsa('[data-search-reset]').forEach((button) => {
    button.addEventListener('click', () => {
      const empty = qs('#search-empty');
      const results = qs('#search-results');
      const input = qs('#search-input');
      if (empty) {
        empty.hidden = true;
      }
      if (results) {
        results.hidden = false;
      }
      if (input) {
        input.value = '线程池';
      }
      const questionCount = qs('#question-count');
      const experienceCount = qs('#experience-count');
      if (questionCount) {
        questionCount.textContent = '3';
      }
      if (experienceCount) {
        experienceCount.textContent = '2';
      }
    });
  });

  const params = new URLSearchParams(window.location.search);
  if (params.get('short') === '1') {
    const banner = qs('#short-banner');
    if (banner) {
      banner.hidden = false;
    }
  }

  const count = Number(params.get('count'));
  if (count > 0) {
    const countEl = qs('#paper-count');
    if (countEl) {
      countEl.textContent = String(count);
    }
    qsa('[data-paper-item]').forEach((item, index) => {
      if (index >= count) {
        item.hidden = true;
      }
    });
  }

  const bindForm = qs('#bind-phone-form');
  if (bindForm) {
    bindForm.addEventListener('submit', (event) => {
      event.preventDefault();
      const modal = bindForm.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
      qsa('[data-phone-status]').forEach((item) => {
        item.textContent = '已绑定 138****8000';
      });
      const bindBanner = qs('[data-bind-banner]');
      if (bindBanner) {
        bindBanner.hidden = true;
      }
      showToast('手机号绑定成功');
    });
  }

  const publishForm = qs('#publish-form');
  if (publishForm) {
    publishForm.addEventListener('submit', (event) => {
      event.preventDefault();
      openModal('publish-success');
    });
  }

  const reportForm = qs('#report-form');
  if (reportForm) {
    reportForm.addEventListener('submit', (event) => {
      event.preventDefault();
      const modal = reportForm.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
      showToast('举报已提交，我们会尽快复核');
    });
  }

  const deleteConfirm = qs('#delete-confirm');
  if (deleteConfirm) {
    deleteConfirm.addEventListener('click', () => {
      const modal = deleteConfirm.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
      showToast('已删除，页面即将返回');
      window.setTimeout(() => {
        window.location.href = 'experiences.html';
      }, 700);
    });
  }

  const cancelAccount = qs('#cancel-account-confirm');
  if (cancelAccount) {
    cancelAccount.addEventListener('click', () => {
      const modal = cancelAccount.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
      showToast('注销申请已提交');
    });
  }

  const pickerConfirm = qs('#picker-confirm');
  if (pickerConfirm) {
    pickerConfirm.addEventListener('click', () => {
      const modal = pickerConfirm.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
      showToast('已引用 2 道题目');
    });
  }

  qsa('[data-share-option]').forEach((button) => {
    button.addEventListener('click', () => {
      const modal = button.closest('.modal');
      if (modal) {
        closeModal(modal);
      }
      showToast(button.dataset.shareOption);
    });
  });

  qsa('[data-read-all]').forEach((button) => {
    button.addEventListener('click', () => {
      qsa('.unread-dot').forEach((dot) => {
        dot.hidden = true;
      });
      showToast('已全部标为已读');
    });
  });

  const loadMore = qs('#load-more');
  if (loadMore) {
    loadMore.addEventListener('click', () => {
      showToast('已全部加载');
    });
  }

  qsa('[data-scroll-to]').forEach((button) => {
    button.addEventListener('click', () => {
      const target = document.getElementById(button.dataset.scrollTo);
      if (target) {
        target.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    });
  });

  qsa('[data-char-count]').forEach((area) => {
    const target = qs('#' + area.dataset.charCount);
    if (!target) {
      return;
    }
    const update = () => {
      target.textContent = area.value.length + '/' + area.maxLength;
    };
    area.addEventListener('input', update);
    update();
  });
});
