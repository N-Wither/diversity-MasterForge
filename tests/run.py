"""Run material, recipe, workshop and foundry checks in the game runtime."""
from pathlib import Path
import os
import subprocess
import sys

root = Path(__file__).resolve().parents[1]
wrapper = root / ("gradlew.bat" if os.name == "nt" else "gradlew")
command = [str(wrapper)] if os.name == "nt" else ["bash", str(wrapper)]
sys.exit(subprocess.call([*command, "-I", "tests/foundry/smoke.gradle", "runFoundrySmoke", *sys.argv[1:]], cwd=root))
