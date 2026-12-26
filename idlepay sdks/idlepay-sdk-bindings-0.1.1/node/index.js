'use strict';

// IdlePay SDK for Node.js and Electron apps (in Electron, run it in the main
// process).
//
// With the user's consent, it shares this device's own internet connection,
// and the app's IdlePay account earns for every full hour the device is
// online. It loads the IdlePay C library shipped next to this file
// (idlepay.dll, libidlepay.so or libidlepay.dylib) or the one IDLEPAY_LIB
// names.
//
//   const idlepay = require('@idlepay/sdk');
//   const dataDir = path.join(app.getPath('userData'), 'idlepay');
//   if (idlepay.consent(dataDir) === null) await idlepay.askConsent({ appName: 'My App', dataDir });
//   if (idlepay.consent(dataDir)) idlepay.start({ key: 'ipsk_...', dataDir, consent: true });
//   console.log(idlepay.status());
//   idlepay.stop();

const fs = require('fs');
const path = require('path');
const koffi = require('koffi');

const LEARN_MORE = 'https://idlepay.io/sharing-agreement';

const names = { win32: 'idlepay.dll', darwin: 'libidlepay.dylib' };
const lib = koffi.load(process.env.IDLEPAY_LIB || path.join(__dirname, names[process.platform] || 'libidlepay.so'));

// Strings the library returns are copied, then freed with IdlePayFree.
const free = lib.func('void IdlePayFree(void *s)');
const ownedStr = koffi.disposable('IdlePayString', 'str', free);

const idlePayStart = lib.func('IdlePayStart', ownedStr, ['str']);
const idlePayStop = lib.func('void IdlePayStop()');
const idlePaySetPaused = lib.func('void IdlePaySetPaused(int paused)');
const idlePayReconnect = lib.func('void IdlePayReconnect()');
const idlePayStatus = lib.func('IdlePayStatus', ownedStr, []);

/**
 * Starts sharing in the background; throws if it can't.
 * @param {{key: string, dataDir: string, consent: boolean, deviceId?: string, name?: string,
 *          maxDailyMB?: number, apiUrl?: string}} o
 */
function start(o) {
  const err = idlePayStart(JSON.stringify({
    key: o.key, data_dir: o.dataDir, consent: !!o.consent, device_id: o.deviceId || '',
    name: o.name || '', max_daily_mb: o.maxDailyMB || 0, api_url: o.apiUrl || '',
  }));
  if (err) {
    throw new Error(err);
  }
}

/** Stops sharing. */
function stop() {
  idlePayStop();
}

/** Pauses (on a metered network, on battery...) or resumes sharing. */
function setPaused(paused) {
  idlePaySetPaused(paused ? 1 : 0);
}

/** Connects again at once; call it when the network changed. */
function reconnect() {
  idlePayReconnect();
}

/** @returns {{running: boolean, state: string, message: string, public_ip: string, device_id: number}} */
function status() {
  return JSON.parse(idlePayStatus());
}

/**
 * Asks the user with IdlePay's standard consent dialog (Electron's main process only) and saves
 * the answer in dataDir (see consent). reward, if set, finishes the sentence "In return, …", for
 * example "you use My App without ads". title, message and the button labels (allow, decline,
 * learnMore) replace IdlePay's English wording, for another language or your own words. Apps with
 * their own consent screen call setConsent instead.
 * @param {{appName: string, dataDir: string, reward?: string, window?: object, title?: string,
 *          message?: string, allow?: string, decline?: string, learnMore?: string}} o
 * @returns {Promise<boolean>} whether the user allowed it
 */
async function askConsent(o) {
  const { dialog, shell } = require('electron');
  const reward = o.reward ? ` In return, ${o.reward.trim().replace(/\.$/, '')}.` : '';
  const opts = {
    type: 'question',
    buttons: [o.allow || 'Allow', o.decline || 'No thanks', o.learnMore || 'Learn more'],
    defaultId: 1,
    cancelId: 1,
    noLink: true,
    title: o.appName,
    message: o.title || `Support ${o.appName} by sharing your connection`,
    detail: o.message || `With your permission, ${o.appName} shares a small part of your unused internet connection with IdlePay. ` +
      `IdlePay's business customers use it to reach public websites, for example to compare prices.${reward}\n\n` +
      '• It never reaches your files, your devices or your home network.\n' +
      `• It only runs while ${o.appName} is open.\n` +
      `• You can turn it off at any time in ${o.appName}'s settings.`,
  };
  for (;;) {
    const { response } = o.window ? await dialog.showMessageBox(o.window, opts) : await dialog.showMessageBox(opts);
    if (response === 2) {
      shell.openExternal(LEARN_MORE);
      continue;
    }
    setConsent(o.dataDir, response === 0);
    return response === 0;
  }
}

const consentFile = (dataDir) => path.join(dataDir, 'consent');

/** The user's saved answer: true, false, or null if they were never asked. */
function consent(dataDir) {
  try {
    return fs.readFileSync(consentFile(dataDir), 'utf8').trim() === 'true';
  } catch {
    return null;
  }
}

/**
 * Saves the user's answer: from your own consent screen, or from the switch in your settings.
 * Turning it off stops sharing at once.
 */
function setConsent(dataDir, agreed) {
  fs.mkdirSync(dataDir, { recursive: true });
  fs.writeFileSync(consentFile(dataDir), agreed ? 'true' : 'false');
  if (!agreed) {
    stop();
  }
}

module.exports = { start, stop, setPaused, reconnect, status, askConsent, consent, setConsent };
