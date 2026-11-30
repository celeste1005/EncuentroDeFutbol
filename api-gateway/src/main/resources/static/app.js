const state = { teams: [], matches: [], results: [], status: "TODOS", date: "" };
const $ = (selector) => document.querySelector(selector);
const escapeHtml = (value) => String(value ?? "").replace(/[&<>"']/g, (char) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[char]);

function initials(name = "") {
  return name.trim().split(/\s+/).slice(0, 2).map((part) => part[0] || "").join("").toUpperCase() || "RF";
}

function prettyDate(dateTime) {
  const date = new Date(dateTime);
  if (Number.isNaN(date.getTime())) return "Fecha por confirmar";
  return new Intl.DateTimeFormat("es-PE", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" }).format(date);
}

function showNotice(message, type = "error") {
  const notice = $("#notice");
  notice.textContent = message;
  notice.classList.toggle("success", type === "success");
  notice.hidden = false;
  window.setTimeout(() => { notice.hidden = true; }, 6000);
}

async function request(url, options) {
  const response = await fetch(url, { headers: { "Content-Type": "application/json", ...(options?.headers || {}) }, ...options });
  if (!response.ok) {
    let detail = `La solicitud falló (${response.status}).`;
    try { const body = await response.json(); detail = body.detail || body.message || detail; } catch { /* Empty error response. */ }
    throw new Error(detail);
  }
  if (response.status === 204) return null;
  return response.json();
}

async function loadData() {
  try {
    const [teams, matches, results] = await Promise.all([
      request("/api/equipos"), request("/api/encuentros"), request("/api/resultados")
    ]);
    state.teams = teams;
    state.matches = matches;
    state.results = results;
    $("#connection-dot").className = "connection-dot online";
    $("#connection-label").textContent = "Servicios conectados";
    render();
  } catch (error) {
    $("#connection-dot").className = "connection-dot offline";
    $("#connection-label").textContent = "Sin conexión";
    $("#match-list").innerHTML = `<div class="empty-state"><div class="empty-mark">!</div><h3>No pudimos cargar la jornada</h3><p>${escapeHtml(error.message)} Comprueba que MySQL, Eureka, los servicios y el Gateway estén iniciados.</p></div>`;
    showNotice("No se pudo consultar la plataforma. Revisa el estado de los servicios.");
  }
}

function render() {
  const resultMap = new Map(state.results.map((result) => [result.encuentroId, result]));
  const teamMap = new Map(state.teams.map((team) => [team.id, team]));
  const visible = state.matches.filter((match) => {
    const statusMatches = state.status === "TODOS" || match.estado === state.status;
    const dateMatches = !state.date || match.fechaHora?.slice(0, 10) === state.date;
    return statusMatches && dateMatches;
  });

  $("#stat-total").textContent = state.matches.length;
  $("#stat-live").textContent = state.matches.filter((match) => match.estado === "EN_JUEGO").length;
  $("#stat-finished").textContent = state.matches.filter((match) => match.estado === "FINALIZADO").length;
  $("#stat-teams").textContent = state.teams.length;
  $("#match-count").textContent = `${visible.length} ${visible.length === 1 ? "ENCUENTRO" : "ENCUENTROS"}`;

  if (!visible.length) {
    $("#match-list").innerHTML = `<div class="empty-state"><div class="empty-mark">⚽</div><h3>${state.matches.length ? "No hay partidos con estos filtros" : "La cancha está lista"}</h3><p>${state.matches.length ? "Prueba otra fecha o estado." : "Registra equipos y programa un encuentro para comenzar."}</p></div>`;
  } else {
    $("#match-list").innerHTML = visible.map((match) => {
      const home = teamMap.get(match.equipoLocalId);
      const away = teamMap.get(match.equipoVisitanteId);
      const result = resultMap.get(match.id);
      const score = result ? `${result.golesLocal} : ${result.golesVisitante}` : "VS";
      return `<article class="match-card">
        <div class="match-meta"><span>${prettyDate(match.fechaHora)}</span><span class="match-status ${String(match.estado).toLowerCase()}">${escapeHtml(match.estado.replaceAll("_", " "))}</span></div>
        <div class="match-body">
          <div class="team-side"><span class="team-badge">${escapeHtml(initials(home?.nombre))}</span><span class="team-name">${escapeHtml(home?.nombre || `Equipo ${match.equipoLocalId}`)}</span></div>
          <div class="score ${result ? "" : "upcoming"}">${score}</div>
          <div class="team-side away"><span class="team-badge">${escapeHtml(initials(away?.nombre))}</span><span class="team-name">${escapeHtml(away?.nombre || `Equipo ${match.equipoVisitanteId}`)}</span></div>
        </div>
        <div class="match-bottom"><span>ENCUENTRO #${match.id}</span><span>${result ? `ACTUALIZADO ${prettyDate(result.actualizadoEn)}` : "SIN MARCADOR"}</span></div>
      </article>`;
    }).join("");
  }

  populateForms(teamMap);
}

function populateForms() {
  const teamOptions = `<option value="">Selecciona</option>` + state.teams.map((team) => `<option value="${team.id}">${escapeHtml(team.nombre)} · ${escapeHtml(team.pais)}</option>`).join("");
  $("#match-form [name=equipoLocalId]").innerHTML = teamOptions;
  $("#match-form [name=equipoVisitanteId]").innerHTML = teamOptions;
  const matchOptions = `<option value="">Selecciona un encuentro</option>` + state.matches.map((match) => {
    const home = state.teams.find((team) => team.id === match.equipoLocalId)?.nombre || `Equipo ${match.equipoLocalId}`;
    const away = state.teams.find((team) => team.id === match.equipoVisitanteId)?.nombre || `Equipo ${match.equipoVisitanteId}`;
    return `<option value="${match.id}">#${match.id} · ${escapeHtml(home)} vs ${escapeHtml(away)}</option>`;
  }).join("");
  $("#result-match").innerHTML = matchOptions;
}

async function submitForm(form, callback) {
  const button = form.querySelector("button[type=submit]");
  button.disabled = true;
  try {
    await callback(new FormData(form));
    form.reset();
    await loadData();
    showNotice("Cambios guardados correctamente.", "success");
  } catch (error) {
    showNotice(error.message);
  } finally {
    button.disabled = false;
  }
}

$("#team-form").addEventListener("submit", (event) => {
  event.preventDefault();
  submitForm(event.currentTarget, (form) => request("/api/equipos", {
    method: "POST", body: JSON.stringify({ nombre: form.get("nombre"), pais: form.get("pais") })
  }));
});

$("#match-form").addEventListener("submit", (event) => {
  event.preventDefault();
  submitForm(event.currentTarget, (form) => request("/api/encuentros", {
    method: "POST", body: JSON.stringify({
      equipoLocalId: Number(form.get("equipoLocalId")),
      equipoVisitanteId: Number(form.get("equipoVisitanteId")),
      fechaHora: form.get("fechaHora")
    })
  }));
});

$("#result-form").addEventListener("submit", (event) => {
  event.preventDefault();
  const encuentroId = Number(new FormData(event.currentTarget).get("encuentroId"));
  submitForm(event.currentTarget, (form) => request(`/api/resultados/${encuentroId}`, {
    method: "PUT", body: JSON.stringify({
      golesLocal: Number(form.get("golesLocal")),
      golesVisitante: Number(form.get("golesVisitante"))
    })
  }));
});

document.querySelectorAll(".filter-pill").forEach((button) => button.addEventListener("click", () => {
  document.querySelector(".filter-pill.selected")?.classList.remove("selected");
  button.classList.add("selected");
  state.status = button.dataset.status;
  render();
}));

$("#filter-date").addEventListener("change", (event) => { state.date = event.target.value; render(); });
loadData();
