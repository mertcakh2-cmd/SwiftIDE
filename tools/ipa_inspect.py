#!/usr/bin/env python3
\"\"\"List IPA ZIP entries without extracting or executing archive contents.\"\"\"
import sys
import zipfile
from pathlib import PurePosixPath

def main(path: str) -> None:
    with zipfile.ZipFile(path) as archive:
        for item in archive.infolist():
            name = PurePosixPath(item.filename)
            if name.is_absolute() or ".." in name.parts:
                print(f"SKIP unsafe path: {item.filename}")
                continue
            print(f"{item.file_size:>10}  {item.filename}")

if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("usage: python ipa_inspect.py app.ipa")
    main(sys.argv[1])
