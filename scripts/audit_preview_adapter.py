"""Pass browser text to the CLI as a temporary Kotlin file."""

import json
from contextlib import redirect_stdout
from io import StringIO
from pathlib import Path
from tempfile import TemporaryDirectory

from audit_compose import main


def audit_source(source, relative_path, version):
    relative = Path(relative_path)
    if relative.is_absolute() or ".." in relative.parts or relative.suffix != ".kt":
        raise ValueError("Expected a relative Kotlin path")
    with TemporaryDirectory() as folder:
        target = Path(folder) / relative
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(source, encoding="utf-8")
        output = StringIO()
        with redirect_stdout(output):
            main([str(target), "--material3", version, "--json"])
        report = json.loads(output.getvalue())
    for finding in report["findings"]:
        finding["file"] = relative.as_posix()
    return json.dumps(report)
