const runtimeUrl = 'https://cdn.jsdelivr.net/pyodide/v314.0.8/full/';
let python;

async function startPython({ auditor, adapter }) {
  const { loadPyodide } = await import(runtimeUrl + 'pyodide.mjs');
  const runtime = await loadPyodide({ indexURL: runtimeUrl });
  runtime.FS.writeFile('/tmp/audit_compose.py', auditor);
  runtime.runPython('import sys\nsys.path.insert(0, "/tmp")\n' + adapter);
  return runtime.globals.get('audit_source');
}

self.onmessage = async ({ data }) => {
  try {
    python ??= startPython(data);
    const auditSource = await python;
    self.postMessage({ report: JSON.parse(auditSource(data.source, data.path, data.version)) });
  } catch (error) {
    self.postMessage({ error: error.message });
  }
};
