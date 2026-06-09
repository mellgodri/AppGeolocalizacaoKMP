# App de Geolocalizacao KMP

Projeto feito em Kotlin Multiplatform para a atividade de geolocalizacao.

A ideia do app e pedir permissao para usar a localizacao do usuario e depois mostrar a latitude e longitude atual.

## O que foi feito

- Tela de permissao de localizacao.
- Botao para permitir o uso da localizacao.
- Botao para iniciar e parar o rastreamento.
- Dashboard com latitude e longitude.
- Interface feita em Compose Multiplatform.
- Codigo separado em `domain`, `data` e `presentation`.

## Decisao tecnica

Usei `expect/actual` para fazer a parte nativa de localizacao no Android e no iOS.

No Android foi usado `LocationManager` e no iOS foi usado `CoreLocation`.

## Dificuldades

A maior dificuldade foi tratar a permissao de localizacao, porque Android e iOS fazem isso de formas diferentes.
