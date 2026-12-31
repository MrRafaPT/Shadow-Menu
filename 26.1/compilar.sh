# build.sh <versão> [pasta do código]
set -e; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; V=${1:-2.5.0}; S=${2:-/home/claude/shadow-menu}
J=/usr/lib/jvm/java-25-openjdk-amd64/bin; cd /tmp/w; CP="mc.jar:$(ls lib/*.jar fa/*.jar mx/*.jar | tr '\n' ':')"
rm -rf out; mkdir out; cp -r $S/src/main/resources/. out/; sed -i "s/\${version}/$V/" out/fabric.mod.json
if [ -n "$PUB" ]; then rm -rf out/assets/shadowmenu/{textures,models}/block/ore; rmdir out/assets/shadowmenu/{textures,models}/block; fi
$J/javac -proc:none --release 25 -encoding UTF-8 -cp "$CP" -d out $(find $S/src -name '*.java') 2>&1 | grep -v 'Cannot find annotation\|cannot find class file\|^Note' || true
mkdir -p out/live/shadowmenu; mv out/shadowmenu/client out/live/shadowmenu/
API=$(grep -oP 'int API = \K\d+' $S/src/client/java/shadowmenu/base/Live.java)
echo "$V $API $(cd out/assets; find . -type f | LC_ALL=C sort | xargs sha256sum | sha256sum | cut -c1-16) 26.1" > out/live/info.txt; cat out/live/info.txt
rm -f shadow-menu-$V.jar; $J/jar cf shadow-menu-$V.jar -C out . ; ls -l shadow-menu-$V.jar
