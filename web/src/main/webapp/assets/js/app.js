(() => {
  'use strict';
  const ctx = window.AGENDACAR_CONTEXT || '';
  const proxy = `${ctx}/api-proxy`;
  const $ = (s, root = document) => root.querySelector(s);
  const $$ = (s, root = document) => [...root.querySelectorAll(s)];
  // Recupera apenas os dados de navegação salvos após o login.
  const readUser = () => {
    try {
      return JSON.parse(sessionStorage.getItem('agendacar.user'));
    } catch {
      return null;
    }
  };

  const toast = (message, error = false) => {
    const element = $('.toast');
    if (!element) return;

    element.textContent = message;
    element.className = `toast show${error ? ' error' : ''}`;
    clearTimeout(element.timer);
    element.timer = setTimeout(() => {
      element.className = 'toast';
    }, 3800);
  };
  async function api(path, options = {}) {
    const response = await fetch(`${proxy}${path}`, { ...options, headers: { 'Content-Type': 'application/json', ...(options.headers || {}) } });
    const text = await response.text(); let data; try { data = text ? JSON.parse(text) : {}; } catch { data = { message: text || 'Resposta inválida da API.' }; }
    if (!response.ok) throw new Error(data.message || `Erro ${response.status}`); return data;
  }
  // Padroniza o envio de formulários e evita cliques repetidos.
  const bindSubmit = (form, handler) => form?.addEventListener('submit', async event => {
    event.preventDefault();
    const button = $('button[type="submit"]', form);
    button.disabled = true;

    try {
      await handler(new FormData(form));
    } catch (error) {
      toast(error.message, true);
    } finally {
      button.disabled = false;
    }
  });
  function nav() {
    const page = document.body.dataset.page; $(`[data-page="${page}"]`)?.classList.add('active');
    const menu = $('.menu-button'), sidebar = $('.sidebar'), scrim = $('.scrim');
    const close = () => { sidebar?.classList.remove('open'); scrim?.classList.remove('show'); menu?.setAttribute('aria-expanded', 'false'); };
    menu?.addEventListener('click', () => { const open = !sidebar.classList.contains('open'); sidebar.classList.toggle('open', open); scrim.classList.toggle('show', open); menu.setAttribute('aria-expanded', String(open)); });
    scrim?.addEventListener('click', close); $$('[data-logout]').forEach(el => el.addEventListener('click', () => { sessionStorage.removeItem('agendacar.user'); location.href = `${ctx}/index.jsp`; }));
  }
  function requireUser() {
    const user = readUser();
    if (!user && document.body.classList.contains('app-shell')) {
      location.href = `${ctx}/index.jsp`;
      return null;
    }
    return user;
  }

  async function login() {
    bindSubmit($('#login-form'), async data => {
      const result = await api('/api/usuarios/login', {
        method: 'POST',
        body: JSON.stringify({
          email: data.get('email'),
          senha: data.get('senha')
        })
      });
      sessionStorage.setItem('agendacar.user', JSON.stringify(result));
      location.href = `${ctx}/inicio.jsp`;
    });
  }

  async function cadastro() {
    bindSubmit($('#cadastro-form'), async data => {
      if (data.get('senha') !== data.get('confirmarSenha')) {
        throw new Error('As senhas não coincidem.');
      }

      const campos = [...data].filter(([key]) => key !== 'confirmarSenha');
      await api('/api/usuarios/cadastrar', {
        method: 'POST',
        body: JSON.stringify(Object.fromEntries(campos))
      });
      toast('Conta criada! Faça seu login.');
      setTimeout(() => {
        location.href = `${ctx}/index.jsp`;
      }, 900);
    });
  }

  function inicio(user) {
    if (!user) return;
    const primeiroNome = (user.nome || 'Usuário').trim().split(/\s+/)[0];
    $$('[data-user-first]').forEach(element => {
      element.textContent = primeiroNome;
    });
    $$('[data-user-initial]').forEach(element => {
      element.textContent = primeiroNome.charAt(0).toUpperCase();
    });
    loadAppointments(user, true);
  }
  async function loadVehicles(user, selects = false) {
    if (!user) return [];
    try {
      const list = await api(`/api/veiculos?usuarioId=${encodeURIComponent(user.id)}`);
      if (selects) {
        const select = $('#veiculo');
        select.innerHTML = '<option value="">Selecione um veículo</option>' + list.map(v => `<option value="${v.id}">${escapeHtml(v.marca)} ${escapeHtml(v.modelo)} — ${escapeHtml(v.placa)}</option>`).join('');
      } else {
        const root = $('#vehicle-list');
        root.innerHTML = list.length ? list.map(vehicleCard).join('') : '<div class="empty">Nenhum veículo cadastrado ainda.</div>';
        $('#vehicle-count') && ($('#vehicle-count').textContent = String(list.length));
        bindVehicleActions(root, user);
      }
      return list;
    } catch (e) {
      toast(e.message, true);
      return [];
    }
  }
  const vehicleCard = v => `<article class="card vehicle-card"><span class="eyebrow">🚗 &nbsp;MEU VEÍCULO</span><h2>${escapeHtml(v.marca)} ${escapeHtml(v.modelo)}</h2><div class="vehicle-meta"><span>Placa: <strong>${escapeHtml(v.placa)}</strong></span><span>Ano: <strong>${v.ano}</strong></span><span>Cor: <strong>${escapeHtml(v.cor || 'Não informada')}</strong></span></div><div class="actions"><a class="button secondary" href="${ctx}/adicionar-veiculo.jsp?id=${v.id}">Editar</a><button class="button danger" type="button" data-delete-vehicle="${v.id}">Excluir</button></div></article>`;
  function bindVehicleActions(root, user) {
    if (!root) return;
    root.onclick = async event => {
      const button = event.target.closest('[data-delete-vehicle]');
      if (!button) return;
      const confirmed = confirm('Deseja excluir este veículo? A exclusão também poderá remover os agendamentos associados, conforme a regra de exclusão em cascata do banco de dados.');
      if (!confirmed) return;
      button.disabled = true;
      try {
        await api(`/api/veiculos?id=${encodeURIComponent(button.dataset.deleteVehicle)}&usuarioId=${encodeURIComponent(user.id)}`, { method: 'DELETE' });
        toast('Veículo excluído com sucesso.');
        await loadVehicles(user);
      } catch (error) {
        toast(error.message, true);
        button.disabled = false;
      }
    };
  }
  async function addVehicle(user) {
    if (!user) return;
    const form = $('#vehicle-form');
    const id = new URLSearchParams(location.search).get('id');
    let current = null;
    if (id) {
      try {
        current = await api(`/api/veiculos?usuarioId=${encodeURIComponent(user.id)}&id=${encodeURIComponent(id)}`);
        form.elements.marca.value = current.marca || '';
        form.elements.modelo.value = current.modelo || '';
        form.elements.ano.value = current.ano || '';
        form.elements.placa.value = current.placa || '';
        form.elements.cor.value = current.cor || '';
        $('[data-vehicle-form-title]').textContent = 'Editar veículo';
        $('[data-vehicle-form-copy]').textContent = 'Atualize os dados do seu veículo.';
        $('[data-vehicle-submit]').textContent = 'SALVAR ALTERAÇÕES';
        $('[data-cancel-edit]').textContent = 'Cancelar edição';
      } catch (error) {
        toast(error.message, true);
        form.querySelectorAll('input, button[type="submit"]').forEach(element => element.disabled = true);
        return;
      }
    }
    bindSubmit(form, async data => {
      const vehicle = { usuarioId: user.id, marca: data.get('marca').trim(), modelo: data.get('modelo').trim(), ano: Number(data.get('ano')), placa: data.get('placa').replace(/[^A-Za-z0-9]/g, '').toUpperCase(), cor: data.get('cor').trim() };
      if (!vehicle.marca || !vehicle.modelo || !vehicle.ano || !vehicle.placa) throw new Error('Preencha os campos obrigatórios.');
      if (current) vehicle.id = current.id;
      await api('/api/veiculos', { method: current ? 'PUT' : 'POST', body: JSON.stringify(vehicle) });
      toast(current ? 'Veículo atualizado com sucesso.' : 'Veículo cadastrado!');
      setTimeout(() => location.href = `${ctx}/veiculos.jsp`, 700);
    });
  }
  async function schedule(user) {
    if (!user) return;
    const form = $('#schedule-form');
    const id = new URLSearchParams(location.search).get('id');
    let current = null;
    await loadVehicles(user, true);
    if (id) {
      try {
        current = await api(`/api/agendamentos?usuarioId=${encodeURIComponent(user.id)}&id=${encodeURIComponent(id)}`);
        if (isCancelled(current)) {
          toast('Agendamentos cancelados não podem ser editados.', true);
          form.querySelectorAll('input, select, textarea, button[type="submit"]').forEach(element => element.disabled = true);
          return;
        }
        form.elements.veiculoId.value = String(current.veiculoId);
        setSelectValue(form.elements.servico, current.servico);
        const [date = '', time = ''] = String(current.dataHora || '').replace('T', ' ').split(' ');
        form.elements.data.value = date;
        setSelectValue(form.elements.horario, time.substring(0, 5));
        form.elements.observacoes.value = current.observacoes || '';
        $('[data-schedule-form-title]').textContent = 'Editar agendamento';
        $('[data-schedule-form-copy]').textContent = 'Atualize os dados do serviço agendado.';
        $('[data-schedule-submit]').textContent = 'SALVAR ALTERAÇÕES';
        $('[data-cancel-edit]').textContent = 'Cancelar edição';
        $('[data-cancel-edit]').href = `${ctx}/agendamentos.jsp`;
      } catch (error) {
        toast(error.message, true);
        form.querySelectorAll('input, select, textarea, button[type="submit"]').forEach(element => element.disabled = true);
        return;
      }
    }
    bindSubmit(form, async data => {
      const appointment = { usuarioId: user.id, veiculoId: Number(data.get('veiculoId')), dataHora: `${data.get('data')} ${data.get('horario')}:00`, servico: data.get('servico'), observacoes: data.get('observacoes').trim(), status: current ? current.status : 'PENDENTE' };
      if (!appointment.veiculoId || !data.get('data') || !data.get('horario') || !appointment.servico) throw new Error('Preencha os campos obrigatórios.');
      if (current) appointment.id = current.id;
      await api('/api/agendamentos', { method: current ? 'PUT' : 'POST', body: JSON.stringify(appointment) });
      toast(current ? 'Agendamento atualizado com sucesso.' : 'Agendamento solicitado!');
      setTimeout(() => location.href = `${ctx}/agendamentos.jsp`, 700);
    });
  }
  async function loadAppointments(user, home = false) { if (!user) return; try { const list = await api(`/api/agendamentos?usuarioId=${encodeURIComponent(user.id)}`); if (home) { const next = list.find(a => (a.status || '').toUpperCase() !== 'CANCELADO'); if (next) { $('[data-next-title]').textContent = next.servico; $('[data-next-copy]').textContent = formatDate(next.dataHora); $('[data-next-status]').textContent = next.status || 'PENDENTE'; } return; } const root=$('#appointment-list'); root.innerHTML=list.length?list.map(appointmentCard).join(''):'<div class="empty">Nenhum agendamento encontrado.</div>'; } catch(e){ toast(e.message,true); } }
  const appointmentCard = a => `<article class="card appointment-card"><div class="card-head"><span class="eyebrow">AGENDAMENTO</span><span class="status ${(a.status || '').toLowerCase()}">${escapeHtml(a.status || 'PENDENTE')}</span></div><h2>${escapeHtml(a.servico)}</h2><div class="appointment-meta"><span>${formatDate(a.dataHora)}</span><span>Veículo #${a.veiculoId}</span></div><div class="actions"><a class="button secondary" href="${ctx}/detalhes-agendamento.jsp?id=${a.id}">Ver detalhes</a>${isCancelled(a) ? '' : `<a class="button secondary" href="${ctx}/agendar.jsp?id=${a.id}">Editar agendamento</a>`}</div></article>`;
  async function appointmentDetail(user) {
    const id = new URLSearchParams(location.search).get('id');
    if (!id) { toast('Agendamento não informado.', true); return; }
    try {
      const appointment = await api(`/api/agendamentos?usuarioId=${encodeURIComponent(user.id)}&id=${encodeURIComponent(id)}`);
      $('[data-detail-status]').textContent = appointment.status || 'PENDENTE';
      $('[data-detail-service]').textContent = appointment.servico;
      $('[data-detail-vehicle]').textContent = `Veículo #${appointment.veiculoId}`;
      $('[data-detail-date]').textContent = formatDate(appointment.dataHora);
      $('[data-detail-notes]').textContent = appointment.observacoes || 'Nenhuma observação.';
      const editButton = $('#edit-appointment');
      const cancelButton = $('#cancel-appointment');
      if (isCancelled(appointment)) {
        editButton.hidden = true;
        cancelButton.hidden = true;
      } else {
        editButton.href = `${ctx}/agendar.jsp?id=${appointment.id}`;
      }
      cancelButton.addEventListener('click', async () => {
        if (!confirm('Deseja cancelar este agendamento?')) return;
        try {
          await api(`/api/agendamentos?id=${appointment.id}&usuarioId=${user.id}`, { method: 'DELETE' });
          toast('Agendamento cancelado.');
          setTimeout(() => location.href = `${ctx}/agendamentos.jsp`, 700);
        } catch (error) {
          toast(error.message, true);
        }
      });
    } catch (error) {
      toast(error.message, true);
    }
  }
  function profile(user) { if(!user)return; $('#profile-name').value=user.nome||''; $('#profile-email').value=user.email||''; const button=$('#edit-profile'); button?.addEventListener('click',()=>toast('A API atual não oferece atualização de perfil.',true)); }
  const escapeHtml = value => String(value ?? '').replace(/[&<>'"]/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;',"'":'&#39;','"':'&quot;'}[c]));
  const isCancelled = appointment => String(appointment?.status || '').trim().toUpperCase() === 'CANCELADO';
  const setSelectValue = (select, value) => {
    const normalized = String(value || '');
    if (normalized && ![...select.options].some(option => option.value === normalized)) select.add(new Option(normalized, normalized));
    select.value = normalized;
  };
  const formatDate = value => { if(!value)return 'Data não informada'; const normalized=String(value).replace(' ','T'); const date=new Date(normalized); return Number.isNaN(date.getTime())?escapeHtml(value):new Intl.DateTimeFormat('pt-BR',{dateStyle:'long',timeStyle:'short'}).format(date); };
  document.addEventListener('DOMContentLoaded', () => { nav(); const page=document.body.dataset.page, user=requireUser(); ({login:()=>login(),cadastro:()=>cadastro(),inicio:()=>inicio(user),veiculos:()=>loadVehicles(user),adicionarVeiculo:()=>addVehicle(user),agendar:()=>schedule(user),agendamentos:()=>loadAppointments(user),detalhes:()=>appointmentDetail(user),perfil:()=>profile(user)}[page]||(()=>{}))(); });
})();
