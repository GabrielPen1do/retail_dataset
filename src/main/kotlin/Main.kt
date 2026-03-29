package org.dataset

private const val DATASET_PATH = "/dados.csv"
private const val REPORT_PATH = "relatorio.pdf"

fun main() {
    val sales = SalesDataLoader.loadFromResource(DATASET_PATH)

    PdfReportGenerator().generate(sales, REPORT_PATH)

    println("Relatorio completo gerado com ${sales.size} vendas em $REPORT_PATH")
}
