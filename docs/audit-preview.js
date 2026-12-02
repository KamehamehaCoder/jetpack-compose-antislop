const byId = (id) => document.getElementById(id);
const form = byId('audit-form');
const source = byId('audit-source');
const sourcePath = byId('audit-path');
const version = byId('audit-version');
const runButton = byId('audit-run');
const reportPanel = byId('audit-report');
const reportSummary = byId('report-summary');
const findings = byId('audit-findings');
const samples = [...form.querySelectorAll('[data-example]')];
const copyButtons = [...document.querySelectorAll('[data-copy]')];
const severityNames = { ERROR: 'Error', WARN: 'Warning', INFO: 'Info' };
let preview;
let example = '';
let worker;

function showStatus(message, kind = '') {
  reportPanel.dataset.kind = kind;
  reportSummary.textContent = message;
  findings.replaceChildren();
  findings.hidden = true;
}

function jumpToLine(line) {
  const lines = source.value.split('\n');
  const start = lines.slice(0, line - 1).reduce((total, text) => total + text.length + 1, 0);
  source.focus();
  source.setSelectionRange(start, start + (lines[line - 1]?.length ?? 0));
  const lineHeight = Number.parseFloat(getComputedStyle(source).lineHeight);
  source.scrollTop = Math.max(0, (line - 1) * lineHeight - source.clientHeight / 3);
  source.scrollLeft = 0;
}

function renderReport(report) {
  const { ERROR: errors, WARN: warnings, INFO: information } = report.summary;
  if (!report.findings.length) {
    showStatus('No findings from the selected checks.', 'clean');
    return;
  }
  const counts = [
    errors ? errors + (errors === 1 ? ' error' : ' errors') : '',
    warnings ? warnings + (warnings === 1 ? ' warning' : ' warnings') : '',
    information ? information + ' info' : '',
  ].filter(Boolean);
  showStatus(counts.join(' · '));
  const rows = document.createDocumentFragment();
  for (const finding of report.findings) {
    const item = document.createElement('li');
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'finding';
    button.dataset.severity = finding.severity;
    const top = document.createElement('span');
    top.className = 'finding-top';
    const severity = document.createElement('span');
    severity.className = 'finding-severity';
    severity.textContent = severityNames[finding.severity];
    const line = document.createElement('span');
    line.textContent = 'Line ' + finding.line;
    top.append(severity, line);
    const rule = document.createElement('code');
    rule.textContent = finding.rule;
    const message = document.createElement('span');
    message.textContent = finding.message;
    button.append(top, rule, message);
    button.addEventListener('click', () => jumpToLine(finding.line));
    item.append(button);
    rows.append(item);
  }
  findings.replaceChildren(rows);
  findings.hidden = false;
}

function syncExampleUrl() {
  const url = new URL(location.href);
  if (example) url.searchParams.set('example', example);
  else url.searchParams.delete('example');
  if (example && version.value !== '1.5.0') url.searchParams.set('material3', version.value);
  else url.searchParams.delete('material3');
  if (url.href !== location.href) history.replaceState(history.state, '', url);
}

function selectExample(name) {
  const sample = preview.examples[name];
  example = name;
  source.value = sample.source;
  sourcePath.value = sample.path;
  sourcePath.setCustomValidity('');
  source.scrollTop = 0;
  source.scrollLeft = 0;
  for (const button of samples) button.setAttribute('aria-pressed', String(button.dataset.example === name));
  renderReport(sample.reports[version.value]);
  syncExampleUrl();
}

function sourceChanged() {
  example = '';
  sourcePath.setCustomValidity('');
  for (const button of samples) button.setAttribute('aria-pressed', 'false');
  showStatus('Run the audit to check the current source.');
  syncExampleUrl();
}

function runAudit(path) {
  return new Promise((resolve, reject) => {
    worker ??= new Worker('./audit-worker.js', { type: 'module' });
    const timeout = window.setTimeout(() => reject(new Error('The browser runtime took too long to respond.')), 45000);
    worker.onmessage = ({ data }) => {
      window.clearTimeout(timeout);
      if (data.error) reject(new Error(data.error));
      else resolve(data.report);
    };
    worker.onerror = () => {
      window.clearTimeout(timeout);
      reject(new Error('The browser runtime could not load.'));
    };
    try {
      worker.postMessage({
        source: source.value,
        path,
        version: version.value,
        auditor: preview.auditor,
        adapter: preview.adapter,
      });
    } catch (error) {
      window.clearTimeout(timeout);
      reject(error);
    }
  });
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (runButton.disabled) return;
  const path = sourcePath.value.trim().replaceAll('\\', '/');
  if (!path.endsWith('.kt') || path.includes(':') || path.split('/').some((part) => !part || part === '.' || part === '..')) {
    sourcePath.setCustomValidity('Enter a Kotlin filename or a relative path ending in .kt.');
    sourcePath.reportValidity();
    return;
  }
  const buttons = [runButton, version, ...samples];
  for (const button of buttons) button.disabled = true;
  source.readOnly = sourcePath.readOnly = true;
  showStatus(worker ? 'Auditing Kotlin source…' : 'Loading Python and running the audit…');
  byId('report-title').focus();
  try {
    renderReport(await runAudit(path));
  } catch {
    worker?.terminate();
    worker = undefined;
    showStatus('Could not run the browser audit. Try again, or use the command-line instructions below.', 'error');
  } finally {
    source.readOnly = sourcePath.readOnly = false;
    for (const button of buttons) button.disabled = false;
  }
});

for (const button of samples) button.addEventListener('click', () => selectExample(button.dataset.example));
source.addEventListener('input', sourceChanged);
sourcePath.addEventListener('input', sourceChanged);
version.addEventListener('change', () => {
  if (example) {
    renderReport(preview.examples[example].reports[version.value]);
    syncExampleUrl();
  } else sourceChanged();
});

for (const button of copyButtons) {
  button.addEventListener('click', async () => {
    const name = button.dataset.copy;
    const feedback = byId('setup-status');
    try {
      await navigator.clipboard.writeText(preview[name]);
      feedback.textContent = name === 'install' ? 'Install command copied.' : 'Workflow copied.';
    } catch {
      const selection = window.getSelection();
      const range = document.createRange();
      range.selectNodeContents(byId('setup-' + name));
      selection.removeAllRanges();
      selection.addRange(range);
      feedback.textContent = 'Text selected. Use your device’s copy command.';
    }
  });
}

try {
  const response = await fetch('./audit-preview.json', { cache: 'no-cache' });
  if (!response.ok) throw new Error('Examples unavailable');
  preview = await response.json();
  const params = new URLSearchParams(location.search);
  const requestedExample = params.get('example');
  const requestedVersion = params.get('material3');
  if ([...version.options].some((option) => option.value === requestedVersion)) version.value = requestedVersion;
  selectExample(Object.hasOwn(preview.examples, requestedExample) ? requestedExample : 'before');
  for (const button of [runButton, ...samples, ...copyButtons]) button.disabled = false;
  for (const button of copyButtons) {
    const name = button.dataset.copy;
    const code = byId('setup-' + name);
    code.textContent = preview[name];
    code.parentElement.hidden = false;
  }
} catch {
  showStatus('Could not load the browser auditor. Use the command-line instructions below.', 'error');
}
