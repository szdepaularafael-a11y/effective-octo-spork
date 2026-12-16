package br.nexus.gemini

data class Template(val id: String, val title: String, val body: String)

/** Modelos de pedido para IA. Servem para ORGANIZAR o que voce pede; nao alteram o modelo. */
object Templates {
    val all: List<Template> = listOf(
        Template("plan", "Planejar tarefa", "Decomponha a tarefa abaixo em etapas hierarquicas. Liste pre-requisitos, riscos e criterios objetivos de conclusao. Nao invente fatos; marque o que for suposicao.\n\nTarefa: [COLE AQUI]"),
        Template("hyp", "Hipoteses e experimentos", "Formule 3 hipoteses concorrentes para o problema, com variaveis, pressupostos e explicacoes alternativas. Para cada hipotese, proponha um experimento que a diferencie das outras.\n\nProblema: [COLE AQUI]"),
        Template("debug", "Diagnosticar erro", "Analise o erro abaixo. Separe: causa confirmada, causa provavel e hipotese nao verificada. Indique a linha ou metrica que motivou cada conclusao. Proponha a menor correcao possivel e um teste que a comprove.\n\nErro: [COLE AQUI]"),
        Template("verify", "Verificar contradicoes", "Revise o texto abaixo procurando contradicoes, afirmacoes sem fonte e passos nao verificados. Liste o que precisa ser confirmado fora desta conversa.\n\nTexto: [COLE AQUI]"),
        Template("honest", "Resposta com confianca", "Responda apenas com o que voce consegue sustentar. Para cada afirmacao informe o nivel de confianca (alto, medio, baixo) e se existe fonte verificavel. Marque claramente o que e suposicao.\n\nPergunta: [COLE AQUI]"),
        Template("exp", "Planejar experimento", "Planeje um experimento reproduzivel: objetivo, linha de base, variavel alterada, metrica, numero de repeticoes e criterio de decisao. Diga como detectar que o resultado foi acaso.\n\nTema: [COLE AQUI]")
    )
    fun byId(id: String): Template? = all.firstOrNull { it.id == id }
}
