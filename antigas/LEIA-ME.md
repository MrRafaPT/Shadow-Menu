# Shadow Menu para 1.21.4 e 1.21.11

- `comum/`: código igual nas duas versões, com nomes Yarn.
- `1.21.4/` e `1.21.11/`: só o que muda em cada uma.
- As texturas, o vídeo e os textos são os da pasta `26.1`.

Os `.jar` foram compilados com `javac --release 21` e convertidos para nomes intermediary com o tiny-remapper (extensão de mixins ligada), sem Gradle.

Tal como na 26.1, `shadowmenu.base` e `shadowmenu.mixin` são a parte fixa e `shadowmenu.client` (dentro de `live/` no `.jar`) troca-se com o jogo aberto.
