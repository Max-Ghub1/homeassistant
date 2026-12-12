/* Mon Home Assistant PWA v1.2.0 — Home Assistant OS REST + WebSocket */

const APP_VERSION = '1.2.0';
const STORAGE_KEY = 'mon_ha_pwa_config_v1';

const defaultLocalUrl = (window.location.protocol.startsWith('http') && window.location.pathname.includes('/local/'))
  ? window.location.origin
  : 'http://homeassistant.local:8123';

function loadConfig() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return { ...defaultConfig(), ...JSON.parse(raw) };
  } catch (_) {}
  return defaultConfig();
}

function defaultConfig() {
  return {
    baseUrl: defaultLocalUrl,
    externalUrl: '',
    accessToken: '',
    userName: 'Maison',
    demoMode: true,
    darkMode: false,
    keepScreenOn: false,
    vacuumEntityId: 'vacuum.roborock',
    tvEntityId: 'media_player.tv_salon',
    shieldEntityId: 'media_player.nvidia_shield',
    shieldRemoteEntityId: 'remote.nvidia_shield'
  };
}

function saveConfig(cfg) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(cfg));
}

function demoData() {
  return {
    lights: [
      { entityId: 'light.hue_lampe_canape', name: 'Lampe Canapé', room: 'Salon', on: true, brightness: 68, kelvin: 2700, color: '#F59E0B' },
      { entityId: 'light.hue_lampe_table', name: 'Lampe Table', room: 'Salon', on: true, brightness: 78, kelvin: 2900, color: '#FB923C' },
      { entityId: 'light.hue_cuisine_plan', name: 'Cuisine', room: 'Cuisine', on: true, brightness: 100, kelvin: 3800, color: '#F59E0B' },
      { entityId: 'light.hue_bandeau_tv', name: 'Hue Play TV', room: 'Salon', on: false, brightness: 55, kelvin: 2600, color: '#A855F7' },
      { entityId: 'light.hue_chambre_chevet', name: 'Chevet Chambre', room: 'Chambre', on: false, brightness: 40, kelvin: 2400, color: '#F59E0B' },
      { entityId: 'light.hue_entree_spots', name: 'Spots Entrée', room: 'Entrée', on: false, brightness: 80, kelvin: 3400, color: '#F59E0B' },
      { entityId: 'light.hue_bureau', name: 'Lampe Bureau', room: 'Bureau', on: false, brightness: 90, kelvin: 4500, color: '#38BDF8' },
      { entityId: 'light.hue_couloir', name: 'Couloir', room: 'Entrée', on: false, brightness: 60, kelvin: 3000, color: '#F59E0B' }
    ],
    shutters: [
      { entityId: 'cover.volet_cuisine_1', name: 'Volet Cuisine 1', room: 'Cuisine', pos: 100 },
      { entityId: 'cover.volet_cuisine_2', name: 'Volet Cuisine 2', room: 'Cuisine', pos: 80 },
      { entityId: 'cover.volet_salon_1', name: 'Volet Salon 1', room: 'Salon', pos: 100 },
      { entityId: 'cover.volet_salon_2', name: 'Volet Salon 2', room: 'Salon', pos: 50 },
      { entityId: 'cover.volet_chambre', name: 'Volet Chambre', room: 'Chambre', pos: 0 }
    ],
    scenes: [
      { id: 'cinema', entityId: null, name: 'Cinéma', subtitle: 'Salon & Shield', icon: '🎬', color: '#A855F7' },
      { id: 'goodnight', entityId: null, name: 'Bonne nuit', subtitle: 'Tout éteindre', icon: '🌙', color: '#6366F1' },
      { id: 'away', entityId: null, name: 'Départ', subtitle: 'Aspirateur ON', icon: '🚶', color: '#10B981' },
      { id: 'morning', entityId: null, name: 'Réveil', subtitle: 'Ouvrir volets', icon: '☀️', color: '#F59E0B' }
    ],
    roomSensors: [
      { entityId: 'sensor.temp_salon', room: 'Salon', tempC: 21.4, humidity: 48 },
      { entityId: 'sensor.temp_cuisine', room: 'Cuisine', tempC: 20.8, humidity: 52 },
      { entityId: 'sensor.temp_chambre', room: 'Chambre', tempC: 19.2, humidity: 50 }
    ],
    energy: { currentPowerW: 420, todayKwh: 8.4 },
    vacuum: {
      entityId: 'vacuum.roborock',
      name: 'Robot Aspirateur',
      status: 'docked',
      battery: 100,
      fan: 'Standard',
      water: 'Moyen',
      area: 48,
      minutes: 42,
      rooms: [
        { id: 'salon', name: 'Salon', selected: true, bg: '#B8D4F2' },
        { id: 'cuisine', name: 'Cuisine', selected: false, bg: '#F5D49B' },
        { id: 'chambre', name: 'Chambre', selected: false, bg: '#F2C2D4' },
        { id: 'bureau', name: 'Bureau', selected: false, bg: '#EFE4A8' },
        { id: 'couloir', name: 'Couloir', selected: false, bg: '#D5C6F2' },
        { id: 'entree', name: 'Entrée', selected: false, bg: '#B8E2C8' }
      ]
    },
    weather: {
      location: 'Paris (Démo)',
      temp: 9, feels: 7, condition: 'Partiellement nuageux', code: 2,
      high: 11, low: 6, wind: 21, humidity: 82, uv: 1, live: false,
      hourly: [
        { h: 'Maint.', t: 9, code: 2 }, { h: '16h', t: 10, code: 1 }, { h: '17h', t: 9, code: 2 },
        { h: '18h', t: 9, code: 3 }, { h: '19h', t: 8, code: 61 }, { h: '20h', t: 8, code: 61 }, { h: '21h', t: 8, code: 3 }
      ],
      days: [
        { d: 'Auj.', code: 2, c: 'Éclaircies', min: 6, max: 11, p: 0 },
        { d: 'Lun.', code: 61, c: 'Averses', min: 8, max: 15, p: 6 },
        { d: 'Mar.', code: 3, c: 'Nuageux', min: 7, max: 12, p: 1 },
        { d: 'Mer.', code: 63, c: 'Pluie', min: 5, max: 10, p: 14 },
        { d: 'Jeu.', code: 1, c: 'Ensoleillé', min: 3, max: 9, p: 0 }
      ]
    },
    media: {
      tvOn: true, shieldOn: true, playing: true, app: 'Netflix', title: 'En lecture sur Shield',
      input: 'HDMI 1 (Shield)', volume: 22, muted: false,
      inputs: ['HDMI 1 (Shield)', 'HDMI 2 (Console)', 'HDMI 3 (eARC)', 'TV Direct'],
      apps: [
        { name: 'Netflix', source: 'Netflix', color: '#E50914' },
        { name: 'YouTube', source: 'YouTube', color: '#FF0000' },
        { name: 'Prime Video', source: 'Prime Video', color: '#00A8E1' },
        { name: 'Disney+', source: 'Disney+', color: '#113CCF' },
        { name: 'Plex', source: 'Plex', color: '#E5A00D' },
        { name: 'Canal+', source: 'myCANAL', color: '#18181B' },
        { name: 'Spotify', source: 'Spotify', color: '#1DB954' },
        { name: 'Twitch', source: 'Twitch', color: '#9146FF' }
      ]
    }
  };
}

const demo = demoData();
const state = {
  tab: 'overview',
  config: loadConfig(),
  lights: demo.lights,
  shutters: demo.shutters,
  scenes: demo.scenes,
  roomSensors: demo.roomSensors,
  energy: demo.energy,
  vacuum: demo.vacuum,
  weather: demo.weather,
  media: demo.media,
  discovered: { vacuums: [], mediaPlayers: [], remotes: [] },
  wsState: 'offline', // offline | connecting | live
  activeBaseUrl: null,
  isExternal: false,
  lightRoomFilter: 'Toutes',
  shutterRoomFilter: 'Toutes',
  showSettings: false,
  settingsMsg: '',
  ambientClock: false
};

let ws = null;
let wakeLock = null;
let toastTimer = null;

function toast(msg) {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove('show'), 2400);
}

function applyThemeAndWakeLock() {
  document.body.classList.toggle('dark', Boolean(state.config.darkMode));
  const metaTheme = document.querySelector('meta[name="theme-color"]');
  if (metaTheme) metaTheme.setAttribute('content', state.config.darkMode ? '#12141A' : '#F1ECE4');
  if (state.config.keepScreenOn && 'wakeLock' in navigator) {
    navigator.wakeLock.request('screen').then((lock) => { wakeLock = lock; }).catch(() => {});
  } else if (wakeLock) {
    wakeLock.release().catch(() => {});
    wakeLock = null;
  }
}

/* --- HOME ASSISTANT OS API & WEBSOCKET --- */

function inferRoom(name) {
  const l = (name || '').toLowerCase();
  if (l.includes('salon') || l.includes('canap') || l.includes('tv')) return 'Salon';
  if (l.includes('cuisine') || l.includes('kitchen')) return 'Cuisine';
  if (l.includes('chambre') || l.includes('chevet')) return 'Chambre';
  if (l.includes('bureau')) return 'Bureau';
  if (l.includes('entr') || l.includes('couloir')) return 'Entrée';
  return 'Maison';
}

function parseLight(entityId, st, attrs = {}) {
  const name = attrs.friendly_name || entityId.replace('light.', '');
  const on = st === 'on';
  const brRaw = attrs.brightness ?? (on ? 255 : 0);
  const brightness = Math.max(0, Math.min(100, Math.round((brRaw / 255) * 100)));
  let color = '#F59E0B';
  if (Array.isArray(attrs.rgb_color) && attrs.rgb_color.length === 3) {
    color = `rgb(${attrs.rgb_color[0]},${attrs.rgb_color[1]},${attrs.rgb_color[2]})`;
  }
  return {
    entityId, name, room: inferRoom(name), on,
    brightness: on && brightness === 0 ? 100 : brightness,
    kelvin: attrs.color_temp_kelvin || 3000,
    color
  };
}

function parseShutter(entityId, st, attrs = {}) {
  const name = attrs.friendly_name || entityId.replace('cover.', '');
  const pos = attrs.current_position !== undefined
    ? Math.max(0, Math.min(100, Number(attrs.current_position)))
    : (st === 'open' ? 100 : 0);
  return { entityId, name, room: inferRoom(name), pos };
}

async function resolveEndpoint(cfg) {
  const local = (cfg.baseUrl || '').trim().replace(/\/+$/, '');
  const ext = (cfg.externalUrl || '').trim().replace(/\/+$/, '');
  if (!ext) return { baseUrl: local, isExternal: false };

  try {
    const ctrl = new AbortController();
    const t = setTimeout(() => ctrl.abort(), 2500);
    const res = await fetch(`${local}/api/`, {
      headers: { Authorization: `Bearer ${cfg.accessToken}` },
      signal: ctrl.signal
    });
    clearTimeout(t);
    if (res.ok) return { baseUrl: local, isExternal: false };
  } catch (_) {}
  return { baseUrl: ext, isExternal: true };
}

async function refreshFromHA() {
  if (state.config.demoMode || !state.config.accessToken) {
    toast('Mode Démo actif');
    return;
  }
  try {
    const ep = await resolveEndpoint(state.config);
    state.activeBaseUrl = ep.baseUrl;
    state.isExternal = ep.isExternal;
    const res = await fetch(`${ep.baseUrl}/api/states`, {
      headers: { Authorization: `Bearer ${state.config.accessToken}` }
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const list = await res.json();

    const lights = [];
    const shutters = [];
    const scenes = [];
    const sensors = [];
    const disc = { vacuums: [], mediaPlayers: [], remotes: [] };
    let powerW = null;
    let energyKwh = null;

    for (const item of list) {
      const id = item.entity_id || '';
      const st = item.state || '';
      const attrs = item.attributes || {};
      if (id.startsWith('vacuum.')) disc.vacuums.push(id);
      if (id.startsWith('media_player.')) disc.mediaPlayers.push(id);
      if (id.startsWith('remote.')) disc.remotes.push(id);

      if (id.startsWith('light.') && st !== 'unavailable') {
        lights.push(parseLight(id, st, attrs));
      } else if (id.startsWith('cover.') && st !== 'unavailable') {
        shutters.push(parseShutter(id, st, attrs));
      } else if (id.startsWith('scene.') && st !== 'unavailable') {
        scenes.push({
          id, entityId: id, name: attrs.friendly_name || id.replace('scene.', ''),
          subtitle: 'Scène HA', icon: '✨', color: '#F59E0B'
        });
      } else if (id.startsWith('sensor.') && !isNaN(Number(st))) {
        const val = Number(st);
        if (attrs.device_class === 'temperature' && sensors.length < 6) {
          sensors.push({ entityId: id, room: inferRoom(attrs.friendly_name || id), tempC: Math.round(val * 10) / 10 });
        } else if (attrs.device_class === 'power' && powerW === null) {
          powerW = Math.round(val);
        } else if (attrs.device_class === 'energy' && energyKwh === null) {
          energyKwh = Math.round(val * 10) / 10;
        }
      } else if (id === state.config.vacuumEntityId) {
        state.vacuum = {
          ...state.vacuum,
          entityId: id,
          name: attrs.friendly_name || state.vacuum.name,
          status: st,
          battery: attrs.battery_level ?? state.vacuum.battery,
          fan: attrs.fan_speed || state.vacuum.fan
        };
      } else if (id === state.config.tvEntityId) {
        state.media.tvOn = !['off', 'unavailable', 'standby'].includes(st);
        if (attrs.volume_level !== undefined) state.media.volume = Math.round(attrs.volume_level * 100);
        if (attrs.is_volume_muted !== undefined) state.media.muted = Boolean(attrs.is_volume_muted);
      } else if (id === state.config.shieldEntityId) {
        state.media.shieldOn = !['off', 'unavailable', 'standby'].includes(st);
        state.media.playing = st === 'playing';
        if (attrs.app_name || attrs.source) state.media.app = attrs.app_name || attrs.source;
        if (attrs.media_title) state.media.title = attrs.media_title;
      }
    }

    if (lights.length) state.lights = lights;
    if (shutters.length) state.shutters = shutters;
    if (scenes.length) state.scenes = scenes;
    if (sensors.length) state.roomSensors = sensors;
    if (powerW !== null || energyKwh !== null) {
      state.energy = { currentPowerW: powerW ?? state.energy.currentPowerW, todayKwh: energyKwh ?? state.energy.todayKwh };
    }
    state.discovered = disc;

    connectWebSocket(ep.baseUrl, state.config.accessToken);
    toast(`Synchronisé (${ep.isExternal ? 'Distant' : 'Local'}) • Temps réel`);
    render();
  } catch (err) {
    toast(`Erreur HA : ${err.message}`);
  }
}

function connectWebSocket(baseUrl, token) {
  if (ws) { try { ws.close(); } catch (_) {} ws = null; }
  const wsUrl = baseUrl.replace(/^https:\/\//, 'wss://').replace(/^http:\/\//, 'ws://') + '/api/websocket';
  state.wsState = 'connecting';
  render();

  ws = new WebSocket(wsUrl);
  ws.onmessage = (evt) => {
    try {
      const msg = JSON.parse(evt.data);
      if (msg.type === 'auth_required') {
        ws.send(JSON.stringify({ type: 'auth', access_token: token }));
      } else if (msg.type === 'auth_ok') {
        state.wsState = 'live';
        ws.send(JSON.stringify({ id: 1, type: 'subscribe_events', event_type: 'state_changed' }));
        render();
      } else if (msg.type === 'event' && msg.event && msg.event.data) {
        const { entity_id, new_state } = msg.event.data;
        if (entity_id && new_state) handleLiveUpdate(entity_id, new_state.state, new_state.attributes || {});
      }
    } catch (_) {}
  };
  ws.onclose = () => { state.wsState = 'offline'; render(); };
  ws.onerror = () => { state.wsState = 'offline'; render(); };
}

function handleLiveUpdate(id, st, attrs) {
  if (id.startsWith('light.')) {
    const upd = parseLight(id, st, attrs);
    const idx = state.lights.findIndex((l) => l.entityId === id);
    if (idx >= 0) state.lights[idx] = upd; else state.lights.push(upd);
    render();
  } else if (id.startsWith('cover.')) {
    const upd = parseShutter(id, st, attrs);
    const idx = state.shutters.findIndex((s) => s.entityId === id);
    if (idx >= 0) state.shutters[idx] = upd; else state.shutters.push(upd);
    render();
  } else if (id === state.config.vacuumEntityId) {
    state.vacuum.status = st;
    if (attrs.battery_level !== undefined) state.vacuum.battery = attrs.battery_level;
    render();
  } else if (id === state.config.tvEntityId) {
    state.media.tvOn = !['off', 'unavailable', 'standby'].includes(st);
    if (attrs.volume_level !== undefined) state.media.volume = Math.round(attrs.volume_level * 100);
    render();
  } else if (id === state.config.shieldEntityId) {
    state.media.shieldOn = !['off', 'unavailable', 'standby'].includes(st);
    state.media.playing = st === 'playing';
    if (attrs.app_name || attrs.source) state.media.app = attrs.app_name || attrs.source;
    render();
  }
}

async function callService(domain, service, payload) {
  if (state.config.demoMode || !state.config.accessToken) return;
  try {
    const base = state.activeBaseUrl || (await resolveEndpoint(state.config)).baseUrl;
    await fetch(`${base}/api/services/${domain}/${service}`, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${state.config.accessToken}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(payload)
    });
  } catch (err) {
    toast(`Erreur service : ${err.message}`);
  }
}

/* --- WEATHER 5 DAYS (OPEN-METEO + GEOLOCATION) --- */

function wmoInfo(code) {
  if (code === 0) return ['☀️', 'Ensoleillé'];
  if (code === 1) return ['🌤️', 'Peu nuageux'];
  if (code === 2) return ['⛅', 'Partiellement nuageux'];
  if (code === 3 || code === 45 || code === 48) return ['☁️', 'Couvert'];
  if ([51, 53, 55, 61, 63, 65, 80, 81, 82].includes(code)) return ['🌧️', 'Pluie'];
  if ([71, 73, 75, 77].includes(code)) return ['❄️', 'Neige'];
  if ([95, 96, 99].includes(code)) return ['⛈️', 'Orage'];
  return ['⛅', 'Variable'];
}

function refreshWeather() {
  if (!('geolocation' in navigator)) return;
  navigator.geolocation.getCurrentPosition(async (pos) => {
    try {
      const { latitude: lat, longitude: lon } = pos.coords;
      const url = `https://api.open-meteo.com/v1/forecast?latitude=${lat}&longitude=${lon}&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m&hourly=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,uv_index_max&forecast_days=5&timezone=auto`;
      const res = await fetch(url);
      if (!res.ok) return;
      const data = await res.json();
      const cur = data.current;
      const d = data.daily;
      const h = data.hourly;
      const nowH = new Date().getHours();
      const hourly = [];
      for (let i = nowH; i < Math.min(nowH + 7, h.time.length); i++) {
        const hr = h.time[i].split('T')[1].slice(0, 2);
        hourly.push({ h: i === nowH ? 'Maint.' : `${hr}h`, t: Math.round(h.temperature_2m[i]), code: h.weather_code[i] });
      }
      const days = d.time.slice(0, 5).map((dt, idx) => {
        const dayName = idx === 0 ? 'Auj.' : new Date(dt).toLocaleDateString('fr-FR', { weekday: 'short' });
        const cap = dayName.charAt(0).toUpperCase() + dayName.slice(1);
        return {
          d: cap,
          code: d.weather_code[idx],
          c: wmoInfo(d.weather_code[idx])[1],
          min: Math.round(d.temperature_2m_min[idx]),
          max: Math.round(d.temperature_2m_max[idx]),
          p: Math.round(d.precipitation_sum[idx] || 0)
        };
      });
      state.weather = {
        location: 'Ma position GPS',
        temp: Math.round(cur.temperature_2m),
        feels: Math.round(cur.apparent_temperature),
        condition: wmoInfo(cur.weather_code)[1],
        code: cur.weather_code,
        high: days[0]?.max ?? Math.round(cur.temperature_2m),
        low: days[0]?.min ?? Math.round(cur.temperature_2m),
        wind: Math.round(cur.wind_speed_10m),
        humidity: Math.round(cur.relative_humidity_2m),
        uv: Math.round(d.uv_index_max?.[0] ?? 1),
        live: true,
        hourly,
        days
      };
      render();
    } catch (_) {}
  }, () => {}, { timeout: 6000 });
}

/* --- ACTIONS --- */

function toggleLight(id) {
  const l = state.lights.find((x) => x.entityId === id);
  if (!l) return;
  l.on = !l.on;
  if (l.on && l.brightness === 0) l.brightness = 75;
  callService('light', l.on ? 'turn_on' : 'turn_off', { entity_id: id });
  render();
}

function setLightBrightness(id, val) {
  const l = state.lights.find((x) => x.entityId === id);
  if (!l) return;
  l.brightness = Number(val);
  l.on = l.brightness > 0;
  if (l.on) callService('light', 'turn_on', { entity_id: id, brightness_pct: l.brightness });
  else callService('light', 'turn_off', { entity_id: id });
  render();
}

function setAllLights(on, room = null) {
  const ids = [];
  state.lights.forEach((l) => {
    if (!room || room === 'Toutes' || l.room === room) {
      l.on = on;
      if (on && l.brightness === 0) l.brightness = 80;
      ids.push(l.entityId);
    }
  });
  callService('light', on ? 'turn_on' : 'turn_off', { entity_id: ids });
  toast(on ? 'Lumières allumées' : 'Lumières éteintes');
  render();
}

function applyHuePreset(id, b, k, color) {
  const l = state.lights.find((x) => x.entityId === id);
  if (!l) return;
  l.on = true; l.brightness = b; l.kelvin = k; l.color = color;
  callService('light', 'turn_on', { entity_id: id, brightness_pct: b, color_temp_kelvin: k });
  render();
}

function setShutterPos(id, pos) {
  const s = state.shutters.find((x) => x.entityId === id);
  if (!s) return;
  s.pos = Number(pos);
  if (s.pos >= 98) callService('cover', 'open_cover', { entity_id: id });
  else if (s.pos <= 2) callService('cover', 'close_cover', { entity_id: id });
  else callService('cover', 'set_cover_position', { entity_id: id, position: s.pos });
  render();
}

function stopShutter(id) {
  callService('cover', 'stop_cover', { entity_id: id });
  toast('Volet arrêté');
}

function setAllShutters(open, room = null) {
  const ids = [];
  state.shutters.forEach((s) => {
    if (!room || room === 'Toutes' || s.room === room) {
      s.pos = open ? 100 : 0;
      ids.push(s.entityId);
    }
  });
  callService('cover', open ? 'open_cover' : 'close_cover', { entity_id: ids });
  toast(open ? 'Ouverture des volets' : 'Fermeture des volets');
  render();
}

function vacAction(act) {
  state.vacuum.status = act;
  const svc = { cleaning: 'start', paused: 'pause', docked: 'stop', returning: 'return_to_base' }[act];
  if (svc) callService('vacuum', svc, { entity_id: state.vacuum.entityId });
  toast(vacLabel(act));
  render();
}

function vacLabel(s) {
  return { docked: 'Sur la base', cleaning: 'Nettoyage en cours', paused: 'En pause', returning: 'Retour à la base' }[s] || s;
}

function shutterLabel(pos) { return pos >= 98 ? 'Ouvert' : pos <= 2 ? 'Fermé' : 'Entrouvert'; }

function triggerScene(sceneId) {
  const sc = state.scenes.find((x) => x.id === sceneId);
  if (!sc) return;
  if (sc.entityId && !state.config.demoMode) {
    callService('scene', 'turn_on', { entity_id: sc.entityId });
    toast(`Scène : ${sc.name}`);
    return;
  }
  if (sceneId === 'cinema') {
    state.lights.forEach((l) => { l.on = l.room === 'Salon'; if (l.on) { l.brightness = 25; l.color = '#A855F7'; } });
    state.shutters.forEach((s) => { if (s.room === 'Salon') s.pos = 0; });
    state.media.tvOn = true; state.media.shieldOn = true; state.media.app = 'Netflix'; state.media.playing = true;
    toast('Ambiance Cinéma activée');
  } else if (sceneId === 'goodnight') {
    setAllLights(false); setAllShutters(false);
    state.media.tvOn = false; state.media.shieldOn = false; state.media.playing = false;
    toast('Routine Bonne nuit activée');
  } else if (sceneId === 'away') {
    setAllLights(false); setAllShutters(false); vacAction('cleaning');
    toast('Départ : tout éteint & aspirateur lancé');
  } else if (sceneId === 'morning') {
    setAllShutters(true);
    state.lights.forEach((l) => { if (l.room === 'Cuisine' || l.room === 'Salon') { l.on = true; l.brightness = 70; l.color = '#F59E0B'; } });
    toast('Routine Réveil activée');
  }
  render();
}

function sendShieldRemote(cmd, label) {
  callService('remote', 'send_command', { entity_id: state.config.shieldRemoteEntityId, command: cmd });
  toast(`Shield : ${label}`);
}

/* --- RENDERING --- */

function renderHeader() {
  const onLights = state.lights.filter((l) => l.on);
  const openShutters = state.shutters.filter((s) => s.pos > 5).length;
  const now = new Date();
  const timeStr = now.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  const dateStr = now.toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' });
  const capDate = dateStr.charAt(0).toUpperCase() + dateStr.slice(1);
  const hr = now.getHours();
  const greet = hr < 12 ? 'Bonjour' : hr < 18 ? 'Bon après-midi' : 'Bonsoir';

  let statusBadge = `<span class="badge" style="background:var(--amber-soft);color:var(--amber)">Démo</span>`;
  if (!state.config.demoMode) {
    const col = state.wsState === 'live' ? 'var(--emerald)' : state.wsState === 'connecting' ? 'var(--amber)' : 'var(--rose)';
    const lbl = state.wsState === 'live' ? 'Temps réel' : state.wsState === 'connecting' ? 'Connexion...' : 'Hors ligne';
    statusBadge = `<span class="badge" style="background:var(--surface-muted);color:${col}">${lbl} • ${state.isExternal ? 'Distant' : 'Local'}</span>`;
  }

  return `
    <div class="row-between" style="align-items:flex-start">
      <div>
        <div class="sub" style="font-size:12px;font-weight:500">${capDate}</div>
        <div style="font-size:26px;font-weight:700;letter-spacing:-0.4px">${greet}, ${state.config.userName}.</div>
        <div class="row gap-1" style="margin-top:3px">
          <span class="sub" style="font-size:12px">${onLights.length} lumières • ${openShutters}/${state.shutters.length} volets ouverts</span>
          ${statusBadge}
        </div>
      </div>
      <div class="row gap-1">
        <span onclick="state.ambientClock=true;render()" title="Mode veille horloge" class="clickable" style="font-size:30px;font-weight:300;padding:0 4px">${timeStr}</span>
        <button class="icon-btn" onclick="state.config.darkMode=!state.config.darkMode;saveConfig(state.config);applyThemeAndWakeLock();render()" title="Thème">${state.config.darkMode ? '☀️' : '🌙'}</button>
        <button class="icon-btn" onclick="refreshFromHA()" title="Synchroniser">↻</button>
        <button class="icon-btn" onclick="state.showSettings=true;state.settingsMsg='';render()" title="Paramètres">⚙️</button>
      </div>
    </div>

    <div class="scroll-x">
      <button class="pill" onclick="state.tab='lights';render()">
        <span class="icon-badge" style="background:${onLights.length ? 'var(--amber)' : 'var(--text-dim)'}">💡</span>
        <span class="col" style="text-align:left">
          <span style="font-size:12px;font-weight:700">${onLights.length ? onLights.length + ' allumées' : 'Éteint'}</span>
          <span class="sub" style="font-size:10px">${onLights.slice(0,2).map((l) => l.name).join(', ') || 'Philips Hue'}</span>
        </span>
      </button>

      <button class="pill" onclick="state.tab='shutters';render()">
        <span class="icon-badge" style="background:${openShutters ? 'var(--sky)' : 'var(--text-dim)'}">🪟</span>
        <span class="col" style="text-align:left">
          <span style="font-size:12px;font-weight:700">Volets (${openShutters}/${state.shutters.length})</span>
          <span class="sub" style="font-size:10px">Cuisine • Salon • Chambre</span>
        </span>
      </button>

      <button class="pill" onclick="state.tab='media';render()">
        <span class="icon-badge" style="background:${state.media.tvOn ? 'var(--indigo)' : 'var(--text-dim)'}">📺</span>
        <span class="col" style="text-align:left">
          <span style="font-size:12px;font-weight:700">${state.media.tvOn ? 'TV allumée' : 'TV en veille'}</span>
          <span class="sub" style="font-size:10px">Shield • ${state.media.app}</span>
        </span>
      </button>

      <button class="pill" onclick="state.tab='vacuum';render()">
        <span class="icon-badge" style="background:${state.vacuum.status === 'cleaning' ? 'var(--emerald)' : 'var(--sky)'}">🤖</span>
        <span class="col" style="text-align:left">
          <span style="font-size:12px;font-weight:700">${vacLabel(state.vacuum.status)}</span>
          <span class="sub" style="font-size:10px">Batterie ${state.vacuum.battery}%</span>
        </span>
      </button>

      <button class="pill" onclick="state.tab='weather';render()">
        <span class="icon-badge" style="background:var(--amber)">${wmoInfo(state.weather.code)[0]}</span>
        <span class="col" style="text-align:left">
          <span style="font-size:12px;font-weight:700">${state.weather.temp}° • ${state.weather.location}</span>
          <span class="sub" style="font-size:10px">${state.weather.condition}</span>
        </span>
      </button>
    </div>
  `;
}

function renderWeatherCard(clickable) {
  const w = state.weather;
  const minW = Math.min(...w.days.map((d) => d.min));
  const maxW = Math.max(...w.days.map((d) => d.max));
  const span = Math.max(1, maxW - minW);

  return `
    <div ${clickable ? 'onclick="state.tab=\'weather\';render()"' : ''} class="glass-card ${clickable ? 'clickable' : ''}">
      <div class="grid-2" style="align-items:center">
        <div class="col gap-2">
          <div class="row-between">
            <div class="row gap-2">
              <span style="font-size:40px">${wmoInfo(w.code)[0]}</span>
              <div>
                <div style="font-size:36px;font-weight:300;line-height:1">${w.temp}°</div>
                <div style="font-size:13px;font-weight:600;margin-top:4px">${w.condition}</div>
                <div class="sub" style="font-size:11px">Max ${w.high}° · Min ${w.low}°</div>
              </div>
            </div>
            <button class="chip" onclick="event.stopPropagation();refreshWeather()">📍 ${w.location}</button>
          </div>
          <div class="row gap-3 sub" style="font-size:12px">
            <span>💨 ${w.wind} km/h</span><span>💧 ${w.humidity}%</span><span>☀️ UV ${w.uv}</span>
          </div>
          <div class="scroll-x" style="padding-top:4px">
            ${w.hourly.map((h) => `
              <div class="col" style="align-items:center;min-width:44px;gap:3px">
                <span class="sub" style="font-size:11px">${h.h}</span>
                <span>${wmoInfo(h.code)[0]}</span>
                <span style="font-size:12px;font-weight:700">${h.t}°</span>
              </div>
            `).join('')}
          </div>
        </div>

        <div class="col gap-2">
          ${w.days.map((d) => {
            const left = ((d.min - minW) / span) * 72;
            const width = Math.max(18, ((d.max - d.min) / span) * 100);
            return `
              <div class="row gap-2" style="font-size:12px">
                <span style="width:42px;font-weight:600">${d.d}</span>
                <span style="width:22px;text-align:center">${wmoInfo(d.code)[0]}</span>
                <span class="sub" style="width:26px;text-align:right">${d.min}°</span>
                <div class="bar-track" style="flex:1;height:6px">
                  <div class="temp-bar" style="left:${left}%;width:${Math.min(100 - left, width)}%"></div>
                </div>
                <span style="width:26px;font-weight:700">${d.max}°</span>
              </div>
            `;
          }).join('')}
        </div>
      </div>
    </div>
  `;
}

function renderOverview() {
  const onLights = state.lights.filter((l) => l.on);
  const sortedLights = [...state.lights].sort((a, b) => Number(b.on) - Number(a.on));
  const openShutters = state.shutters.filter((s) => s.pos > 5).length;
  const shutterRooms = [...new Set(state.shutters.map((s) => s.room))].map((room) => {
    const list = state.shutters.filter((s) => s.room === room);
    const avg = Math.round(list.reduce((a, b) => a + b.pos, 0) / list.length);
    return { room, count: list.length, avg };
  });

  return `
    <!-- Quick Scenes -->
    <div class="col gap-1">
      <div style="font-size:14px;font-weight:700;padding:0 4px">Scènes & Routines rapides</div>
      <div class="scroll-x">
        ${state.scenes.map((sc) => `
          <button class="pill" style="padding:8px 14px" onclick="triggerScene('${sc.id}')">
            <span class="icon-badge" style="background:${sc.color}33;color:${sc.color}">${sc.icon}</span>
            <span class="col" style="text-align:left">
              <span style="font-size:13px;font-weight:700">${sc.name}</span>
              <span class="sub" style="font-size:10px">${sc.subtitle}</span>
            </span>
          </button>
        `).join('')}
      </div>
    </div>

    ${renderWeatherCard(true)}

    <!-- Philips Hue Lights -->
    <div class="col gap-2">
      <div class="row-between" style="padding:0 4px">
        <div class="row gap-1 clickable" onclick="state.tab='lights';render()">
          <span style="font-size:16px;font-weight:700">Éclairage Philips Hue</span>
          <span class="badge" style="background:var(--amber-soft);color:var(--amber)">${onLights.length} allumée${onLights.length > 1 ? 's' : ''}</span>
        </div>
        <div class="row gap-1">
          ${onLights.length ? `<button class="btn btn-muted btn-sm" onclick="setAllLights(false)">Tout éteindre</button>` : ''}
          <button class="btn btn-sm" style="background:transparent;color:var(--amber)" onclick="state.tab='lights';render()">Réglages ›</button>
        </div>
      </div>
      <div class="sub" style="font-size:12px;padding:0 4px">
        ${onLights.length ? 'Allumées : ' + onLights.map((l) => `${l.name} (${l.brightness}%)`).join(' • ') : 'Toutes les lumières Philips Hue sont éteintes.'}
      </div>
      <div class="grid-lights">
        ${sortedLights.map((l) => `
          <div class="light-tile ${l.on ? 'on' : ''}" onclick="toggleLight('${l.entityId}')">
            <div class="row-between" style="margin-bottom:10px">
              <span class="icon-badge" style="background:${l.on ? 'var(--amber-soft)' : 'var(--surface-muted)'};color:${l.on ? 'var(--amber)' : 'var(--text-sub)'}">💡</span>
              <span style="font-size:12px;font-weight:700;color:${l.on ? 'var(--text-main)' : 'var(--text-dim)'}">${l.on ? l.brightness + '%' : 'Off'}</span>
            </div>
            <div style="font-size:14px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${l.name}</div>
            <div class="sub" style="font-size:11px;margin-bottom:10px">${l.room}</div>
            <div class="bar-track">
              ${l.on ? `<div style="height:100%;width:${l.brightness}%;background:${l.color};border-radius:999px"></div>` : ''}
            </div>
          </div>
        `).join('')}
      </div>
    </div>

    <!-- Volets roulants -->
    <div class="glass-card clickable" onclick="state.tab='shutters';render()">
      <div class="row-between" style="margin-bottom:12px">
        <div class="row gap-1">
          <span style="font-size:16px;font-weight:700">Volets roulants</span>
          <span class="badge" style="background:var(--sky-soft);color:var(--sky)">${openShutters}/${state.shutters.length} ouverts</span>
        </div>
        <div class="row gap-1" onclick="event.stopPropagation()">
          <button class="btn btn-muted btn-sm" onclick="setAllShutters(true)">Ouvrir</button>
          <button class="btn btn-muted btn-sm" onclick="setAllShutters(false)">Fermer</button>
        </div>
      </div>
      <div class="grid-3">
        ${shutterRooms.map((r) => `
          <div class="muted-box col gap-1">
            <div class="row-between" style="font-size:12px">
              <span style="font-weight:700">${r.room}</span>
              <span class="sub">${r.count}</span>
            </div>
            <div class="bar-track" style="height:6px">
              <div style="height:100%;width:${r.avg}%;background:var(--sky);border-radius:999px"></div>
            </div>
            <span class="sub" style="font-size:10px">${r.avg}% ouvert</span>
          </div>
        `).join('')}
      </div>
    </div>

    <!-- Capteurs & Énergie -->
    <div class="glass-card">
      <div class="row-between" style="margin-bottom:12px">
        <span style="font-size:16px;font-weight:700">Capteurs & Énergie</span>
        <span class="badge" style="background:var(--emerald-soft);color:var(--emerald)">⚡ ${state.energy.currentPowerW} W • ${state.energy.todayKwh} kWh</span>
      </div>
      <div class="grid-3">
        ${state.roomSensors.map((s) => `
          <div class="muted-box col" style="gap:3px">
            <span class="sub" style="font-size:11px">${s.room}</span>
            <span style="font-size:15px;font-weight:700">🌡️ ${s.tempC}°C</span>
            ${s.humidity ? `<span class="dim" style="font-size:10px">${s.humidity}% hum.</span>` : ''}
          </div>
        `).join('')}
      </div>
    </div>

    <!-- TV & Shield + Vacuum -->
    <div class="grid-2">
      <div class="glass-card col gap-2 clickable" onclick="state.tab='media';render()">
        <div class="row-between">
          <div>
            <div style="font-size:16px;font-weight:700">TV & NVIDIA Shield</div>
            <div class="sub" style="font-size:12px">${state.media.tvOn ? 'Allumée • ' + state.media.app : 'En veille'}</div>
          </div>
          <button class="icon-btn" style="background:${state.media.tvOn ? 'var(--amber)' : 'var(--surface-muted)'};color:${state.media.tvOn ? '#fff' : 'var(--text-sub)'}" onclick="event.stopPropagation();state.media.tvOn=!state.media.tvOn;callService('media_player',state.media.tvOn?'turn_on':'turn_off',{entity_id:state.config.tvEntityId});render()">⏻</button>
        </div>
        <div class="tv-banner ${state.media.tvOn ? '' : 'off'}">
          <div class="row-between" style="font-size:11px">
            <span style="font-weight:700">SHIELD • ${state.media.app}</span>
            <span style="opacity:0.8">Télécommande ›</span>
          </div>
          <div class="row-between">
            <div>
              <div style="font-size:14px;font-weight:700">${state.media.tvOn ? state.media.title : 'Écran éteint'}</div>
              <div style="font-size:11px;opacity:0.75">${state.media.input}</div>
            </div>
            <button class="icon-btn" style="background:rgba(255,255,255,0.2);border:none;color:#fff" onclick="event.stopPropagation();state.media.playing=!state.media.playing;callService('media_player','media_play_pause',{entity_id:state.config.shieldEntityId});render()">${state.media.playing ? '⏸' : '▶'}</button>
          </div>
        </div>
      </div>

      <div class="glass-card col gap-2 clickable" onclick="state.tab='vacuum';render()">
        <div class="row-between">
          <div>
            <div style="font-size:16px;font-weight:700">${state.vacuum.name}</div>
            <div class="sub" style="font-size:12px">${vacLabel(state.vacuum.status)}</div>
          </div>
          <span class="badge" style="background:var(--emerald-soft);color:var(--emerald)">🔋 ${state.vacuum.battery}%</span>
        </div>
        <div class="row gap-2" onclick="event.stopPropagation()">
          <button class="btn ${state.vacuum.status === 'cleaning' ? 'btn-amber' : 'btn-dark'}" style="flex:1" onclick="vacAction('${state.vacuum.status === 'cleaning' ? 'paused' : 'cleaning'}')">
            ${state.vacuum.status === 'cleaning' ? '⏸ Interrompre' : '▶ Nettoyer'}
          </button>
          <button class="btn btn-muted" onclick="vacAction('returning')">🏠 Base</button>
        </div>
      </div>
    </div>
  `;
}

function renderLightsTab() {
  const rooms = ['Toutes', ...new Set(state.lights.map((l) => l.room))];
  const filtered = state.lightRoomFilter === 'Toutes' ? state.lights : state.lights.filter((l) => l.room === state.lightRoomFilter);
  const onCount = filtered.filter((l) => l.on).length;

  return `
    <div class="glass-card col gap-3">
      <div class="row-between wrap">
        <div>
          <div style="font-size:20px;font-weight:700">Philips Hue</div>
          <div class="sub" style="font-size:13px">${onCount} sur ${filtered.length} lumières allumées</div>
        </div>
        <div class="row gap-1">
          <button class="btn btn-amber btn-sm" onclick="setAllLights(true,'${state.lightRoomFilter}')">Tout allumer</button>
          <button class="btn btn-muted btn-sm" onclick="setAllLights(false,'${state.lightRoomFilter}')">Tout éteindre</button>
        </div>
      </div>
      <div class="scroll-x">
        ${rooms.map((r) => `<button class="chip ${state.lightRoomFilter === r ? 'active' : ''}" onclick="state.lightRoomFilter='${r}';render()">${r}</button>`).join('')}
      </div>
    </div>

    <div class="grid-2">
      ${filtered.map((l) => `
        <div class="light-tile ${l.on ? 'on' : ''} col gap-2" style="cursor:default">
          <div class="row-between">
            <div>
              <div style="font-size:15px;font-weight:700">${l.name}</div>
              <div class="sub" style="font-size:12px">${l.room} • ${l.on ? l.brightness + '% • ' + l.kelvin + 'K' : 'Éteinte'}</div>
            </div>
            <button class="btn btn-sm ${l.on ? 'btn-amber' : 'btn-muted'}" onclick="toggleLight('${l.entityId}')">${l.on ? 'ON' : 'OFF'}</button>
          </div>
          <input type="range" min="0" max="100" value="${l.on ? l.brightness : 0}" oninput="setLightBrightness('${l.entityId}', this.value)" />
          <div class="scroll-x">
            <button class="chip" onclick="applyHuePreset('${l.entityId}',55,2400,'#F59E0B')">🟠 Détente</button>
            <button class="chip" onclick="applyHuePreset('${l.entityId}',85,3200,'#FB923C')">📖 Lecture</button>
            <button class="chip" onclick="applyHuePreset('${l.entityId}',100,4800,'#38BDF8')">🔵 Concentré</button>
            <button class="chip" onclick="applyHuePreset('${l.entityId}',35,2600,'#A855F7')">🟣 Cinéma</button>
          </div>
        </div>
      `).join('')}
    </div>
  `;
}

function renderShuttersTab() {
  const rooms = ['Toutes', ...new Set(state.shutters.map((s) => s.room))];
  const filtered = state.shutterRoomFilter === 'Toutes' ? state.shutters : state.shutters.filter((s) => s.room === state.shutterRoomFilter);
  const openCount = filtered.filter((s) => s.pos > 5).length;

  return `
    <div class="glass-card col gap-3">
      <div class="row-between wrap">
        <div>
          <div style="font-size:20px;font-weight:700">Volets roulants</div>
          <div class="sub" style="font-size:13px">${openCount} sur ${filtered.length} ouverts ou entrouverts</div>
        </div>
        <div class="row gap-1">
          <button class="btn btn-amber btn-sm" onclick="setAllShutters(true,'${state.shutterRoomFilter}')">▲ Tout ouvrir</button>
          <button class="btn btn-muted btn-sm" onclick="callService('cover','stop_cover',{entity_id:'all'});toast('Arrêt des volets')">⏹</button>
          <button class="btn btn-dark btn-sm" onclick="setAllShutters(false,'${state.shutterRoomFilter}')">▼ Tout fermer</button>
        </div>
      </div>
      <div class="scroll-x">
        ${rooms.map((r) => `<button class="chip ${state.shutterRoomFilter === r ? 'active' : ''}" onclick="state.shutterRoomFilter='${r}';render()">${r}</button>`).join('')}
      </div>
    </div>

    <div class="grid-2">
      ${filtered.map((s) => `
        <div class="glass-card col gap-2">
          <div class="row-between">
            <div class="row gap-2">
              <div style="width:38px;height:44px;border-radius:10px;background:var(--sky-soft);overflow:hidden">
                <div style="width:100%;height:${100 - s.pos}%;background:var(--text-sub);opacity:0.75"></div>
              </div>
              <div>
                <div style="font-size:15px;font-weight:700">${s.name}</div>
                <div class="sub" style="font-size:12px">${s.room} • ${shutterLabel(s.pos)}</div>
              </div>
            </div>
            <span class="badge" style="background:var(--sky-soft);color:var(--sky)">${s.pos}%</span>
          </div>
          <div class="row gap-2">
            <span class="dim" style="font-size:11px">Fermé</span>
            <input type="range" min="0" max="100" value="${s.pos}" oninput="setShutterPos('${s.entityId}', this.value)" />
            <span class="dim" style="font-size:11px">Ouvert</span>
          </div>
          <div class="grid-3">
            <button class="btn btn-sm ${s.pos >= 98 ? 'btn-dark' : 'btn-muted'}" onclick="setShutterPos('${s.entityId}',100)">▲ Ouvrir</button>
            <button class="btn btn-sm btn-muted" onclick="stopShutter('${s.entityId}')">⏹ Stop</button>
            <button class="btn btn-sm ${s.pos <= 2 ? 'btn-dark' : 'btn-muted'}" onclick="setShutterPos('${s.entityId}',0)">▼ Fermer</button>
          </div>
        </div>
      `).join('')}
    </div>
  `;
}

function renderVacuumTab() {
  const v = state.vacuum;
  const running = v.status === 'cleaning';
  return `
    <div class="grid-2">
      <div class="glass-card col gap-3">
        <div class="row-between">
          <div>
            <div style="font-size:20px;font-weight:700">${v.name}</div>
            <div class="sub" style="font-size:13px">${vacLabel(v.status)}</div>
          </div>
          <span class="badge" style="background:var(--emerald-soft);color:var(--emerald)">🔋 ${v.battery}%</span>
        </div>
        <div class="grid-3">
          <div class="muted-box" style="text-align:center"><div style="font-weight:700">${v.area} m²</div><div class="sub" style="font-size:11px">Surface</div></div>
          <div class="muted-box" style="text-align:center"><div style="font-weight:700">${v.minutes} min</div><div class="sub" style="font-size:11px">Durée</div></div>
          <div class="muted-box" style="text-align:center"><div style="font-weight:700">${v.fan}</div><div class="sub" style="font-size:11px">Puissance</div></div>
        </div>
        <div class="row gap-2">
          <button class="btn ${running ? 'btn-amber' : 'btn-dark'}" style="flex:1" onclick="vacAction('${running ? 'paused' : 'cleaning'}')">${running ? '⏸ Mettre en pause' : '▶ Lancer un cycle'}</button>
          ${running || v.status === 'paused' ? `<button class="btn btn-rose" onclick="vacAction('docked')">⏹ Arrêter</button>` : ''}
        </div>
        <div class="row gap-2">
          <button class="btn btn-muted" style="flex:1" onclick="vacAction('returning')">🏠 Retour base</button>
          <button class="btn btn-muted" style="flex:1" onclick="callService('vacuum','locate',{entity_id:state.vacuum.entityId});toast('Signal sonore envoyé')">📍 Localiser</button>
        </div>
      </div>

      <div class="glass-card col gap-3">
        <div style="font-size:15px;font-weight:700">Plan des pièces</div>
        <div class="grid-3 muted-box">
          ${v.rooms.map((r) => `
            <button onclick="const rm=state.vacuum.rooms.find(x=>x.id==='${r.id}');rm.selected=!rm.selected;render()" style="height:48px;border-radius:10px;border:${r.selected ? '2px solid #1E222B' : 'none'};background:${r.bg};color:#1C1917;font-size:11px;font-weight:700;opacity:${r.selected ? 1 : 0.65};cursor:pointer">${r.name}</button>
          `).join('')}
        </div>
        <div style="font-size:13px;font-weight:700">Puissance d'aspiration</div>
        <div class="grid-4">
          ${['Silencieux', 'Standard', 'Turbo', 'Max'].map((f) => `<button class="chip ${v.fan === f ? 'active' : ''}" style="justify-content:center" onclick="state.vacuum.fan='${f}';callService('vacuum','set_fan_speed',{entity_id:state.vacuum.entityId,fan_speed:'${f}'});render()">${f}</button>`).join('')}
        </div>
      </div>
    </div>
  `;
}

function renderMediaTab() {
  const m = state.media;
  return `
    <div class="grid-2">
      <div class="col gap-3">
        <div class="glass-card col gap-3">
          <div>
            <div style="font-size:20px;font-weight:700">TV & NVIDIA Shield</div>
            <div class="sub" style="font-size:12px">${m.tvOn ? m.app + ' • ' + m.input : 'En veille'}</div>
          </div>
          <div class="grid-2" style="grid-template-columns:1fr 1fr">
            <button class="muted-box clickable row gap-2" style="border:none;text-align:left;background:${m.tvOn ? 'var(--amber-soft)' : 'var(--surface-muted)'}" onclick="state.media.tvOn=!state.media.tvOn;callService('media_player',state.media.tvOn?'turn_on':'turn_off',{entity_id:state.config.tvEntityId});render()">
              <span class="icon-badge" style="background:${m.tvOn ? 'var(--amber)' : 'var(--text-dim)'}">📺</span>
              <span class="col"><span style="font-size:13px;font-weight:700">Télévision</span><span class="sub" style="font-size:11px">${m.tvOn ? 'Allumée' : 'Éteinte'}</span></span>
            </button>
            <button class="muted-box clickable row gap-2" style="border:none;text-align:left;background:${m.shieldOn ? 'var(--amber-soft)' : 'var(--surface-muted)'}" onclick="state.media.shieldOn=!state.media.shieldOn;callService('media_player',state.media.shieldOn?'turn_on':'turn_off',{entity_id:state.config.shieldEntityId});render()">
              <span class="icon-badge" style="background:${m.shieldOn ? 'var(--amber)' : 'var(--text-dim)'}">🎮</span>
              <span class="col"><span style="font-size:13px;font-weight:700">NVIDIA Shield</span><span class="sub" style="font-size:11px">${m.shieldOn ? m.app : 'Veille'}</span></span>
            </button>
          </div>
          <div class="scroll-x">
            ${m.inputs.map((inp) => `<button class="chip ${m.input === inp ? 'active' : ''}" onclick="state.media.input='${inp}';callService('media_player','select_source',{entity_id:state.config.tvEntityId,source:'${inp}'});toast('Source : ${inp}');render()">${inp}</button>`).join('')}
          </div>
        </div>

        <div class="glass-card col gap-2">
          <div style="font-size:15px;font-weight:700">Applications NVIDIA Shield</div>
          <div class="grid-4">
            ${m.apps.map((a) => `
              <button class="muted-box clickable col" style="border:${m.app === a.name ? '2px solid var(--amber)' : 'none'};align-items:center;gap:5px" onclick="state.media.tvOn=true;state.media.shieldOn=true;state.media.app='${a.name}';callService('media_player','select_source',{entity_id:state.config.shieldEntityId,source:'${a.source}'});toast('Lancement ${a.name}');render()">
                <span style="width:10px;height:10px;border-radius:50%;background:${a.color}"></span>
                <span style="font-size:11px;font-weight:700">${a.name}</span>
              </button>
            `).join('')}
          </div>
        </div>
      </div>

      <div class="glass-card col gap-3">
        <div>
          <div style="font-size:17px;font-weight:700">Télécommande NVIDIA Shield</div>
          <div class="sub" style="font-size:12px">Navigation D-Pad, lecture et volume TV</div>
        </div>
        <div class="col" style="align-items:center;gap:10px">
          <button class="dpad-btn" onclick="sendShieldRemote('DPAD_UP','Haut')">▲</button>
          <div class="row gap-4">
            <button class="dpad-btn" onclick="sendShieldRemote('DPAD_LEFT','Gauche')">◀</button>
            <button class="dpad-ok" onclick="sendShieldRemote('DPAD_CENTER','OK')">OK</button>
            <button class="dpad-btn" onclick="sendShieldRemote('DPAD_RIGHT','Droite')">▶</button>
          </div>
          <button class="dpad-btn" onclick="sendShieldRemote('DPAD_DOWN','Bas')">▼</button>
        </div>
        <div class="row" style="justify-content:space-evenly">
          <button class="chip" onclick="sendShieldRemote('BACK','Retour')">↩ Retour</button>
          <button class="chip" onclick="sendShieldRemote('HOME','Accueil')">🏠 Accueil</button>
          <button class="chip" onclick="sendShieldRemote('MENU','Menu')">☰ Menu</button>
        </div>
        <div class="row" style="justify-content:space-evenly">
          <button class="dpad-btn" onclick="sendShieldRemote('MEDIA_REWIND','Retour rapide')">⏪</button>
          <button class="dpad-ok" style="background:var(--amber);color:#fff" onclick="state.media.playing=!state.media.playing;callService('media_player','media_play_pause',{entity_id:state.config.shieldEntityId});render()">${m.playing ? '⏸' : '▶'}</button>
          <button class="dpad-btn" onclick="sendShieldRemote('MEDIA_FAST_FORWARD','Avance rapide')">⏩</button>
        </div>
        <div class="row gap-2">
          <button class="icon-btn" onclick="state.media.muted=!state.media.muted;callService('media_player','volume_mute',{entity_id:state.config.tvEntityId,is_volume_muted:state.media.muted});render()">${m.muted ? '🔇' : '🔊'}</button>
          <input type="range" min="0" max="100" value="${m.volume}" oninput="state.media.volume=Number(this.value);state.media.muted=false;callService('media_player','volume_set',{entity_id:state.config.tvEntityId,volume_level:state.media.volume/100});render()" />
          <span style="font-size:12px;font-weight:700;width:36px;text-align:right">${m.volume}%</span>
        </div>
      </div>
    </div>
  `;
}

function renderSettingsModal() {
  if (!state.showSettings) return '';
  const c = state.config;
  const pickRow = (fieldId, list) => !list.length ? '' : `
    <div class="scroll-x" style="margin-top:6px">
      ${list.map((id) => `<button type="button" class="chip" onclick="document.getElementById('${fieldId}').value='${id}'">${id}</button>`).join('')}
    </div>`;

  return `
    <div class="modal-backdrop" onclick="state.showSettings=false;render()">
      <div class="modal-card" onclick="event.stopPropagation()">
        <div class="row-between">
          <span style="font-size:18px;font-weight:700">Configuration</span>
          <span style="font-size:12px;font-weight:700;color:var(--amber)">v${APP_VERSION}</span>
        </div>

        <label class="row-between">
          <span class="col"><span style="font-size:14px;font-weight:600">Thème sombre</span><span class="sub" style="font-size:11px">Interface sombre reposante</span></span>
          <input id="cfg_dark" type="checkbox" ${c.darkMode ? 'checked' : ''} />
        </label>

        <label class="row-between">
          <span class="col"><span style="font-size:14px;font-weight:600">Mode Tablette / iPad mural</span><span class="sub" style="font-size:11px">Empêche la mise en veille de l'écran</span></span>
          <input id="cfg_wake" type="checkbox" ${c.keepScreenOn ? 'checked' : ''} />
        </label>

        <label class="row-between">
          <span class="col"><span style="font-size:14px;font-weight:600">Mode Démo</span><span class="sub" style="font-size:11px">Désactivez pour connecter Home Assistant OS</span></span>
          <input id="cfg_demo" type="checkbox" ${c.demoMode ? 'checked' : ''} onchange="document.getElementById('ha_fields').style.display=this.checked?'none':'flex'" />
        </label>

        <div>
          <label class="field-label">Prénom / Nom de la maison</label>
          <input id="cfg_user" class="text-input" value="${c.userName}" />
        </div>

        <div id="ha_fields" class="col gap-2" style="display:${c.demoMode ? 'none' : 'flex'}">
          <div>
            <label class="field-label">URL Locale Home Assistant OS</label>
            <input id="cfg_url" class="text-input" value="${c.baseUrl}" placeholder="http://homeassistant.local:8123" />
          </div>
          <div>
            <label class="field-label">URL Externe (Nabu Casa / HTTPS — optionnel)</label>
            <input id="cfg_ext" class="text-input" value="${c.externalUrl}" placeholder="https://xxxxx.ui.nabu.casa" />
          </div>
          <div>
            <label class="field-label">Jeton d'accès longue durée (Token)</label>
            <input id="cfg_token" class="text-input" type="password" value="${c.accessToken}" />
          </div>

          <button type="button" class="btn btn-muted" onclick="testSettingsConnection()">Tester & Découvrir les entités</button>
          ${state.settingsMsg ? `<div style="font-size:12px;font-weight:600;color:${state.settingsMsg.startsWith('Connecté') ? 'var(--emerald)' : 'var(--rose)'}">${state.settingsMsg}</div>` : ''}

          <div>
            <label class="field-label">Entité Robot Aspirateur</label>
            <input id="cfg_vac" class="text-input" value="${c.vacuumEntityId}" />
            ${pickRow('cfg_vac', state.discovered.vacuums)}
          </div>
          <div>
            <label class="field-label">Entité TV (media_player)</label>
            <input id="cfg_tv" class="text-input" value="${c.tvEntityId}" />
            ${pickRow('cfg_tv', state.discovered.mediaPlayers)}
          </div>
          <div>
            <label class="field-label">Entité NVIDIA Shield (media_player)</label>
            <input id="cfg_shield" class="text-input" value="${c.shieldEntityId}" />
            ${pickRow('cfg_shield', state.discovered.mediaPlayers)}
          </div>
          <div>
            <label class="field-label">Entité Télécommande Shield (remote)</label>
            <input id="cfg_remote" class="text-input" value="${c.shieldRemoteEntityId}" />
            ${pickRow('cfg_remote', state.discovered.remotes)}
          </div>
        </div>

        <div class="row gap-2" style="margin-top:6px">
          <button class="btn btn-muted" style="flex:1" onclick="state.showSettings=false;render()">Annuler</button>
          <button class="btn btn-dark" style="flex:1" onclick="applySettingsFromModal()">Enregistrer</button>
        </div>
      </div>
    </div>
  `;
}

function readSettingsFromModal() {
  return {
    baseUrl: (document.getElementById('cfg_url')?.value || state.config.baseUrl).trim().replace(/\/+$/, ''),
    externalUrl: (document.getElementById('cfg_ext')?.value || '').trim().replace(/\/+$/, ''),
    accessToken: (document.getElementById('cfg_token')?.value || '').trim(),
    userName: (document.getElementById('cfg_user')?.value || 'Maison').trim() || 'Maison',
    demoMode: Boolean(document.getElementById('cfg_demo')?.checked),
    darkMode: Boolean(document.getElementById('cfg_dark')?.checked),
    keepScreenOn: Boolean(document.getElementById('cfg_wake')?.checked),
    vacuumEntityId: (document.getElementById('cfg_vac')?.value || 'vacuum.roborock').trim(),
    tvEntityId: (document.getElementById('cfg_tv')?.value || 'media_player.tv_salon').trim(),
    shieldEntityId: (document.getElementById('cfg_shield')?.value || 'media_player.nvidia_shield').trim(),
    shieldRemoteEntityId: (document.getElementById('cfg_remote')?.value || 'remote.nvidia_shield').trim()
  };
}

async function testSettingsConnection() {
  const cfg = readSettingsFromModal();
  state.settingsMsg = 'Test en cours...';
  render();
  try {
    const ep = await resolveEndpoint(cfg);
    const res = await fetch(`${ep.baseUrl}/api/states`, { headers: { Authorization: `Bearer ${cfg.accessToken}` } });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const list = await res.json();
    state.discovered = {
      vacuums: list.map((x) => x.entity_id).filter((id) => id.startsWith('vacuum.')),
      mediaPlayers: list.map((x) => x.entity_id).filter((id) => id.startsWith('media_player.')),
      remotes: list.map((x) => x.entity_id).filter((id) => id.startsWith('remote.'))
    };
    state.settingsMsg = `Connecté (${ep.isExternal ? 'Distant' : 'Local'}) • ${list.length} entités trouvées`;
  } catch (err) {
    state.settingsMsg = `Échec : ${err.message}`;
  }
  render();
}

function applySettingsFromModal() {
  state.config = readSettingsFromModal();
  saveConfig(state.config);
  state.showSettings = false;
  applyThemeAndWakeLock();
  if (state.config.demoMode) {
    if (ws) { try { ws.close(); } catch (_) {} ws = null; }
    state.wsState = 'offline';
    const d = demoData();
    state.lights = d.lights; state.shutters = d.shutters; state.scenes = d.scenes;
    state.roomSensors = d.roomSensors; state.energy = d.energy;
    toast('Mode Démo activé');
    render();
  } else {
    refreshFromHA();
  }
}

function renderAmbientClock() {
  if (!state.ambientClock) return '';
  const now = new Date();
  const timeStr = now.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  const dateStr = now.toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' });
  return `
    <div class="ambient-overlay" onclick="state.ambientClock=false;render()">
      <div style="font-size:84px;font-weight:200;letter-spacing:-2px">${timeStr}</div>
      <div style="font-size:18px;color:#A8A6A1">${dateStr.charAt(0).toUpperCase() + dateStr.slice(1)}</div>
      <div style="font-size:15px;color:var(--amber);font-weight:600;margin-top:8px">${wmoInfo(state.weather.code)[0]} ${state.weather.temp}°C • ${state.weather.condition}</div>
      <div style="font-size:12px;color:#6B7280;margin-top:24px">Touchez l'écran pour quitter le mode veille</div>
    </div>
  `;
}

function renderBottomNav() {
  const onCount = state.lights.filter((l) => l.on).length;
  const tabs = [
    { id: 'overview', label: 'Accueil', icon: '🏠' },
    { id: 'lights', label: 'Éclairage', icon: '💡', badge: onCount },
    { id: 'shutters', label: 'Volets', icon: '🪟' },
    { id: 'vacuum', label: 'Aspirateur', icon: '🤖' },
    { id: 'weather', label: 'Météo', icon: '☀️' },
    { id: 'media', label: 'TV', icon: '📺' }
  ];
  document.getElementById('bottom-nav').innerHTML = tabs.map((t) => {
    const active = state.tab === t.id;
    return `
      <button class="nav-item ${active ? 'active' : ''}" onclick="state.tab='${t.id}';render()">
        <span>${t.icon}</span>
        ${active ? `<span>${t.label}</span>` : ''}
        ${t.badge ? `<span style="width:17px;height:17px;border-radius:50%;background:var(--amber);color:#fff;font-size:10px;display:inline-flex;align-items:center;justify-content:center;font-weight:700">${t.badge}</span>` : ''}
      </button>
    `;
  }).join('');
}

function render() {
  let body = '';
  if (state.tab === 'overview') body = renderOverview();
  else if (state.tab === 'lights') body = renderLightsTab();
  else if (state.tab === 'shutters') body = renderShuttersTab();
  else if (state.tab === 'vacuum') body = renderVacuumTab();
  else if (state.tab === 'weather') body = renderWeatherCard(false);
  else if (state.tab === 'media') body = renderMediaTab();

  document.getElementById('app').innerHTML =
    renderHeader() + body + `<div class="dim" style="text-align:center;font-size:11px;padding-top:6px">Mon Home Assistant • v${APP_VERSION}</div>`;
  renderBottomNav();
  document.getElementById('modal-root').innerHTML = renderSettingsModal();
  document.getElementById('ambient-root').innerHTML = renderAmbientClock();
}

applyThemeAndWakeLock();
render();
refreshWeather();
if (!state.config.demoMode && state.config.accessToken) {
  refreshFromHA();
}
setInterval(() => render(), 30000);
