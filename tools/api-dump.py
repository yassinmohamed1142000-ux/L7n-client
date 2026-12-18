#!/usr/bin/env python3
"""Lists the members of game and Fabric API classes as the REAL jars have them (javap), for porting Reaper to another
Minecraft version. Run by .github/workflows/build.yml on GitHub after Gradle has downloaded and mapped the game; it needs the
Gradle cache of that build (~/.gradle/caches), so it does not run anywhere else.

usage: api-dump.py OUT CLASSES_OUT STUBS_SRC EXTRA_FILE
  OUT          text file that receives one block per class ("=== name", then javap -p output)
  CLASSES_OUT  text file that receives the names of every net.minecraft and net.fabricmc.fabric.api class found
  STUBS_SRC    tools/api-stubs/src: every net/minecraft class named there is dumped
  EXTRA_FILE   tools/api-dump-extra.txt: more classes to dump, one per line; "#" starts a comment; a trailing * means
               "every class whose name starts with this"
"""
import os, subprocess, sys, zipfile

out_path, classes_path, stubs_src, extra_path = sys.argv[1:5]
caches = os.path.expanduser('~/.gradle/caches')

jars = []
for dirpath, _, names in os.walk(caches):
    for n in names:
        if n.endswith('.jar') and not n.endswith('-sources.jar'):
            jars.append(os.path.join(dirpath, n))

mc_jar = None
fabric_jars = []
for j in jars:
    try:
        with zipfile.ZipFile(j) as z:
            names = z.namelist()
            if mc_jar is None and 'net/minecraft/client/Minecraft.class' in names:
                mc_jar = j
            elif any(n.startswith('net/fabricmc/fabric/api/') and n.endswith('.class') for n in names):
                # keep only the jars that were remapped to Mojang's names: the originals mention class_NNNN
                probe = next((n for n in names if n.startswith('net/fabricmc/fabric/') and n.endswith('.class')), None)
                if probe and b'net/minecraft/' in z.read(probe) and b'class_' not in z.read(probe):
                    fabric_jars.append(j)
    except Exception:
        pass

out = open(out_path, 'w', encoding='utf-8')
out.write('minecraft jar: %s\nfabric jars: %d\n' % (mc_jar, len(fabric_jars)))
if not mc_jar:
    sys.exit(0)

classes = {}
for j in [mc_jar] + fabric_jars:
    with zipfile.ZipFile(j) as z:
        for n in z.namelist():
            if n.endswith('.class') and (n.startswith('net/minecraft/') or n.startswith('net/fabricmc/fabric/api/')):
                classes[n[:-6].replace('/', '.')] = j
with open(classes_path, 'w') as f:
    f.write('\n'.join(sorted(classes)) + '\n')

wanted = []
for dirpath, _, names in os.walk(os.path.join(stubs_src, 'net', 'minecraft')):
    for n in sorted(names):
        if n.endswith('.java'):
            wanted.append(os.path.relpath(os.path.join(dirpath, n), stubs_src)[:-5].replace(os.sep, '.'))
if os.path.exists(extra_path):
    for line in open(extra_path):
        line = line.split('#')[0].strip()
        if not line:
            continue
        if line.endswith('*'):
            wanted += sorted(c for c in classes if c.startswith(line[:-1]) and '$' not in c)
        else:
            wanted.append(line)

classpath = os.pathsep.join([mc_jar] + fabric_jars)
seen = set()
for c in wanted:
    if c in seen:
        continue
    seen.add(c)
    out.write('=== %s\n' % c)
    out.flush()
    nested = sorted(k for k in classes if k.startswith(c + '$'))
    for name in [c] + nested:
        if name != c:
            out.write('--- %s\n' % name)
            out.flush()
        r = subprocess.run(['javap', '-p', '-cp', classpath, name], capture_output=True, text=True)
        out.write(r.stdout if r.returncode == 0 else '(javap: %s)\n' % (r.stderr.strip().split('\n')[0]))
out.close()
