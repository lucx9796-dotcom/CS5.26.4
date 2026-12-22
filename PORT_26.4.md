# Port para 26.4 (em partes)

## Parte 1 (feita, sem compilar)
- Versões: MC 26.4, Loader 0.20.1, Fabric API 0.169.3+26.4, Loom 1.19.7, Gradle 9.8.0
- Comandos: StringArgument/IntegerArgument, CommandPermissionLevels, sugestões via SuggestionProviders.serverOnly
- Condições de dinâmica saíram do requires() e passaram para CommandGate (conferidas ao executar)

## Parte 2 (feita, sem compilar)
- F3 (marca d'água) e brilho da cabeça de dragão registrados pelos registros de cliente
- ClientSuggestionProvider -> ClientSuggestionContext; corações: Gui -> Hud
- Telas (Dinamicas e Tab): só usam widgets padrão, sem mudança

## Parte 3 (conferência, sem compilar)
- Mixins, sons, itens, dados e recursos cruzados com o guia da 26.4: nenhuma outra mudança identificada
- Isso não garante o build: o guia não lista tudo

## Testar no jogo (ajustes que podem falhar sem erro)
- Corações de hardcore
- /desaparecer (seletores, TAB do chat e lista de denúncia)
- Lua grande e vermelha do Expurgo
- Animação do totem da Relíquia da Imortalidade
- Armadura escondida pela invisibilidade
- Relíquias não entrarem em receitas
