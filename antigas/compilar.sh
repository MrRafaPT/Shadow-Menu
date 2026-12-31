# build.sh <versão>: compila com nomes yarn e converte para intermediary
set -e; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; V=$1; P=/home/claude/shadow-menu-antigas; S=/home/claude/shadow-menu; cd /tmp/old; B=build/$V; rm -rf $B; mkdir -p $B/named
J=/usr/lib/jvm/java-25-openjdk-amd64/bin; CP="$V/named.jar:$(ls $V/fa/*.jar /tmp/w/lib/*.jar /tmp/w/mx/*.jar | tr '\n' ':')"
$J/javac -proc:none -Xmaxerrs 200 --release 21 -encoding UTF-8 -cp "$CP" -d $B/named $(find $P/comum $P/$V -name '*.java') > $B/log 2>&1 || { grep -A2 'error:' $B/log; exit 1; }
grep -A2 'deprec' $B/log | head -5 || true
$J/jar cf $B/named.jar -C $B/named .
java -cp "tools:tr:$(ls /tmp/w/lib/*.jar | tr '\n' ':')" Map $V/m.tiny named intermediary $B/named.jar $B/i.jar $V/named.jar $V/fa/*.jar /tmp/w/mx/*.jar $(ls /tmp/w/lib/sponge-mixin*.jar)
mkdir $B/x; (cd $B/x; unzip -q ../i.jar; rm -rf META-INF); cp -r $S/src/main/resources/. $B/x/; cp $P/$V/shadowmenu.client.mixins.json $B/x/; [ -d $P/$V/recursos ] && cp -r $P/$V/recursos/. $B/x/
sed -i "s/\${version}/$(cat $P/versao)/; s/~26.1/$V/; s/\"java\": \">=25\"/\"java\": \">=21\"/" $B/x/fabric.mod.json
rm -f $B/shadow-menu-$V.jar; if [ -n "$PUB" ]; then rm -rf $B/x/assets/shadowmenu/{textures,models}/block/ore; rmdir $B/x/assets/shadowmenu/{textures,models}/block; fi
mkdir -p $B/x/live/shadowmenu; mv $B/x/shadowmenu/client $B/x/live/shadowmenu/
API=$(grep -oP "int API = \K\d+" $P/comum/shadowmenu/base/Live.java); echo "$(cat $P/versao) $API $(cd $B/x/assets; find . -type f | LC_ALL=C sort | xargs sha256sum | sha256sum | cut -c1-16) $V" > $B/x/live/info.txt; cat $B/x/live/info.txt
$J/jar cf $B/shadow-menu-$V.jar -C $B/x .; ls -l $B/shadow-menu-$V.jar
