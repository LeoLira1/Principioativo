package br.com.camda.principioativo.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaMatcherTest {

    private val matcher = PaMatcher(
        mapOf(
            "DECTOMAX INJETAVEL FRASCO 500ML" to "Doramectina",
            "ROUNDUP ORIGINAL MAIS" to "Glifosato",
            "INSEMAX POUR ON 1L" to "Cipermetrina + Clorpirifós",
        ),
    )

    @Test fun sufixoGenericoNaoCasaProdutosDiferentes() {
        // 78–82% iguais só pelo "INJETAVEL FRASCO": herdavam "Doramectina" por engano
        assertEquals("", matcher.lookup("AMOX JA INJETAVEL FRASCO 100ML"))
        assertEquals("", matcher.lookup("LACTOCINA INJETAVEL FRASCO 100ML"))
        assertEquals("", matcher.lookup("TREO ACE INJETAVEL FRASCO 500ML"))
        assertEquals("", matcher.lookup("TIGUVON SPOT ON 1L"))
        assertEquals("", matcher.lookup("INJETAVEL FRASCO 100ML")) // só palavras genéricas
    }

    @Test fun mesmoProdutoContinuaCasando() {
        assertEquals("Doramectina", matcher.lookup("DECTOMAX INJETAVEL FRASCO 500ML"))
        assertEquals("Doramectina", matcher.lookup("Dectomax injetável frasco 500 ml"))
        assertEquals("Cipermetrina + Clorpirifós", matcher.lookup("INSEMAX POUR ON 5L"))
        assertEquals("Glifosato", matcher.lookup("ROUNDUP ORIGINAL MAIS 20L"))
    }

    @Test fun nomeParecidoNaoDefinePaSoViraSugestao() {
        assertEquals("", matcher.lookup("DECTOMAX INJ FRASCO 1000ML"))
        assertEquals("", matcher.lookup("ROUNDUP ORIGINAL MAIZ 5L"))
        assertEquals(SugestaoPa("Doramectina", "DECTOMAX INJETAVEL FRASCO 500ML"), matcher.sugerir("DECTOMAX INJ FRASCO 1000ML"))
        assertEquals(SugestaoPa("Glifosato", "ROUNDUP ORIGINAL MAIS"), matcher.sugerir("ROUNDUP ORIGINAL MAIZ 5L"))
        // "…MAI" está contido em "…MAIS": casa por "chave contém o nome", não por semelhança
        assertEquals("Glifosato", matcher.lookup("ROUNDUP ORIGINAL MAI 5L"))
        // quem já tem P.A., quem não parece com nada e nome só de palavras genéricas: sem sugestão
        assertNull(matcher.sugerir("ROUNDUP ORIGINAL MAIS 20L"))
        assertNull(matcher.sugerir("AMOX JA INJETAVEL FRASCO 100ML"))
        assertNull(matcher.sugerir("INJETAVEL FRASCO 100ML"))
    }

    /** Casos reais: cada um herdava, por semelhança, o P.A. do segundo. */
    @Test fun magnumPeritoZeusTauraNaoHerdamDeNomeParecido() {
        val outros = mapOf(
            "INSETICIDA MAXSAN 5L" to "Dinotefuram + Piriproxifem",
            "INSETICIDA SPERTO 10KG" to "Acetamiprido + Bifentrina",
            "INSETICIDA TERMINUS 10L" to "Acetamiprido + Lambda-cialotrina",
            "INSETICIDA BAZUKA 216 SL 20L" to "Metomil",
        )
        val proprios = mapOf(
            "INSETICIDA MAGNUM 5KG" to "Acefato",
            "INSETICIDA PERITO 970 SG 10KG" to "Acefato",
            "INSETICIDA ZEUS 10L" to "Dinotefuram + Lambda-cialotrina",
            "INSETICIDA TAURA 200 EC 5L" to "Piriproxifem",
        )
        val sem = PaMatcher(outros)
        val com = PaMatcher(outros + proprios)
        for ((nome, pa) in proprios) {
            assertEquals(nome, "", sem.lookup(nome))
            assertEquals(nome, pa, com.lookup(nome))
            assertNull(com.sugerir(nome))
        }
        assertEquals("INSETICIDA SPERTO 10KG", sem.sugerir("INSETICIDA PERITO 970 SG 10KG")?.produto)
    }

    @Test fun miolo() {
        assertEquals("AMOX JA", miolo("AMOX JA INJETAVEL FRASCO 100ML"))
        assertEquals("INSEMAX", miolo("INSEMAX POUR ON 1L"))
        assertEquals("", miolo("USO TOPICO FRASCO 5L"))
    }
}
