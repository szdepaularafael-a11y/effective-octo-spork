# NEXUS GEMINI X — app complementar (projeto novo)
Tudo está nesta pasta única `NexusGeminiX/`.

## O que é e o que NÃO é
- **Não modifica o app Gemini** (pacote `com.google.android.apps.bard`): ele é da Google, o modelo roda nos servidores dela e o APK é assinado por ela. Não é possível melhorar a IA editando o APK.
- É um **app independente** com um painel flutuante (bolha) que: abre o Gemini, copia modelos de pedido (planejar, hipóteses/experimentos, diagnosticar erro, verificar contradições, resposta com confiança, planejar experimento) e registra se funcionou ou não, para ranquear os modelos pelo SEU histórico.
- **Não compilado por mim.** Compile pelo GitHub Actions (aba Actions → Build NEXUS GEMINI X) e baixe o artefato `NEXUS-GEMINI-X-debug-apk`. Se falhar, envie o log.

## Estado
| Recurso | Estado |
|---|---|
| Ranking/estatística dos modelos (suavização de Laplace, codec, testes) | IMPLEMENTADO (testado no CI) |
| Bolha flutuante, painel, copiar para a área de transferência, abrir Gemini | IMPLEMENTADO, AGUARDANDO TESTE NO APARELHO |
| Melhorar a inteligência do Gemini / alterar o modelo | NÃO SUPORTADO |
| Laboratório científico, CodeForge, grafo de conhecimento, observabilidade | PLANEJADO |
