package org.dataset

import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.Rectangle
import com.lowagie.text.pdf.ColumnText
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfPageEventHelper
import com.lowagie.text.pdf.PdfTemplate
import com.lowagie.text.pdf.PdfWriter
import java.awt.Color
import java.io.FileOutputStream

class PdfReportGenerator {
    fun generate(sales: List<Sales>, outputPath: String) {
        val document = Document()
        val writer = PdfWriter.getInstance(document, FileOutputStream(outputPath))
        writer.pageEvent = ReportPageEvent()
        document.open()

        addSectionHeader(
            document = document,
            title = "TABELAS DE FREQUENCIA",
            subtitle = "Distribuicoes, proporcoes e faturamento consolidado"
        )
        addTable(document, SalesAnalytics.continentFrequency(sales))
        addTable(document, SalesAnalytics.categoryFrequency(sales))
        addTable(document, SalesAnalytics.monthlyRevenue(sales))
        addTable(document, SalesAnalytics.topCountries(sales))

        addSectionHeader(
            document = document,
            title = "TABELAS CRUZADAS",
            subtitle = "Frequencias absolutas entre categorias, continentes e meses",
            newPage = true
        )
        addCrossTable(
            document = document,
            titleText = "Tabela Cruzada: Product Category x Continent",
            crossTable = SalesAnalytics.categoryByContinent(sales)
        )

        addCrossTable(
            document = document,
            titleText = "Tabela Cruzada: Continent x Month",
            crossTable = SalesAnalytics.continentByMonth(sales),
            compact = true,
            useLandscapePage = true
        )

        addCrossTable(
            document = document,
            titleText = "Tabela Cruzada: Product Category x Month",
            crossTable = SalesAnalytics.categoryByMonth(sales),
            compact = true,
            useLandscapePage = true
        )

        addSectionHeader(
            document = document,
            title = "MEDIDAS DESCRITIVAS",
            subtitle = "Resumo estatistico geral e estratificado de Quantity, UnitPrice e Total_Sale",
            newPage = true
        )
        SalesAnalytics.descriptiveStatisticSections(sales).forEach { section ->
            addTable(document, section)
        }

        document.close()
    }

    private fun addSectionHeader(
        document: Document,
        title: String,
        subtitle: String,
        newPage: Boolean = false
    ) {
        if (newPage) {
            document.newPage()
        }

        val wrapper = PdfPTable(1)
        wrapper.widthPercentage = 100f

        val titleCell = PdfPCell(Phrase(title, Font(Font.HELVETICA, 16f, Font.BOLD, Color.WHITE)))
        titleCell.horizontalAlignment = Element.ALIGN_CENTER
        titleCell.paddingTop = 10f
        titleCell.paddingBottom = 8f
        titleCell.backgroundColor = Color(35, 64, 99)
        titleCell.border = Rectangle.NO_BORDER
        wrapper.addCell(titleCell)

        val subtitleCell = PdfPCell(Phrase(subtitle, Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)))
        subtitleCell.horizontalAlignment = Element.ALIGN_CENTER
        subtitleCell.paddingTop = 8f
        subtitleCell.paddingBottom = 10f
        subtitleCell.backgroundColor = Color(235, 240, 247)
        subtitleCell.border = Rectangle.NO_BORDER
        wrapper.addCell(subtitleCell)

        document.add(wrapper)
        document.add(Paragraph(" "))
    }

    private fun addTable(document: Document, section: TableSection) {
        if (section.useLandscapePage) {
            document.setPageSize(PageSize.A4.rotate())
            document.newPage()
        }

        val title = Paragraph(section.title, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingAfter = 8f
        title.spacingBefore = 6f
        document.add(title)

        val table = PdfPTable(section.headers.size)
        table.widthPercentage = 100f

        section.headers.forEachIndexed { index, header ->
            val fontSize = if (section.compact) 9f else 11f
            val cell = PdfPCell(Phrase(header, Font(Font.HELVETICA, fontSize, Font.BOLD, Color.WHITE)))
            cell.horizontalAlignment = Element.ALIGN_CENTER
            cell.verticalAlignment = Element.ALIGN_MIDDLE
            cell.paddingTop = 6f
            cell.paddingBottom = 6f
            cell.backgroundColor = if (index % 2 == 0) Color(57, 88, 128) else Color(76, 112, 156)
            cell.border = Rectangle.NO_BORDER
            table.addCell(cell)
        }

        section.rows.forEachIndexed { rowIndex, row ->
            row.forEach { value ->
                table.addCell(
                    PdfPCell(
                        Phrase(value, Font(Font.HELVETICA, if (section.compact) 8f else 10f))
                    ).apply {
                        horizontalAlignment = Element.ALIGN_CENTER
                        verticalAlignment = Element.ALIGN_MIDDLE
                        paddingTop = 5f
                        paddingBottom = 5f
                        backgroundColor = if (rowIndex % 2 == 0) Color(248, 250, 252) else Color.WHITE
                        borderColor = Color(220, 226, 234)
                        borderWidthBottom = 0.5f
                        borderWidthTop = 0f
                        borderWidthLeft = 0f
                        borderWidthRight = 0f
                    }
                )
            }
        }

        document.add(table)
        document.add(Paragraph(" "))

        if (section.useLandscapePage) {
            document.setPageSize(PageSize.A4)
        }
    }

    private fun addCrossTable(
        document: Document,
        titleText: String,
        crossTable: CrossTableData,
        compact: Boolean = false,
        useLandscapePage: Boolean = false
    ) {
        if (useLandscapePage) {
            document.setPageSize(PageSize.A4.rotate())
            document.newPage()
        }

        val title = Paragraph(titleText, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingBefore = 6f
        title.spacingAfter = 8f
        document.add(title)

        val table = PdfPTable(crossTable.columnHeaders.size + 2)
        table.widthPercentage = 100f
        table.setWidths(buildCrossTableWidths(crossTable.columnHeaders.size, compact))

        table.addCell(createHeaderCell(crossTable.rowHeader, rowSpan = 2, compact = compact))
        table.addCell(
            createHeaderCell(
                crossTable.columnGroupHeader,
                colSpan = crossTable.columnHeaders.size,
                compact = compact
            )
        )
        table.addCell(createHeaderCell("Total", rowSpan = 2, compact = compact))

        crossTable.columnHeaders.forEach { columnHeader ->
            table.addCell(createHeaderCell(columnHeader, compact = compact))
        }

        crossTable.rows.forEach { row ->
            row.forEachIndexed { index, value ->
                val alignment = if (index == 0) Element.ALIGN_LEFT else Element.ALIGN_CENTER
                table.addCell(createBodyCell(value, alignment, compact))
            }
        }

        document.add(table)
        document.add(Paragraph(" "))

        if (useLandscapePage) {
            document.setPageSize(PageSize.A4)
        }
    }

    private fun buildCrossTableWidths(columnCount: Int, compact: Boolean): FloatArray {
        val firstColumnWidth = if (compact) 2.8f else 2.2f
        val dataColumnWidth = if (compact) 1.0f else 1.2f
        val totalColumnWidth = if (compact) 1.1f else 1.2f

        return floatArrayOf(firstColumnWidth, *FloatArray(columnCount) { dataColumnWidth }, totalColumnWidth)
    }

    private fun createHeaderCell(
        text: String,
        rowSpan: Int = 1,
        colSpan: Int = 1,
        compact: Boolean = false
    ): PdfPCell {
        val fontSize = if (compact) 9f else 12f

        return PdfPCell(Phrase(text, Font(Font.HELVETICA, fontSize, Font.BOLD))).apply {
            horizontalAlignment = Element.ALIGN_CENTER
            verticalAlignment = Element.ALIGN_MIDDLE
            paddingTop = 6f
            paddingBottom = 6f
            backgroundColor = Color(57, 88, 128)
            phrase = Phrase(text, Font(Font.HELVETICA, fontSize, Font.BOLD, Color.WHITE))
            border = Rectangle.NO_BORDER
            rowspan = rowSpan
            colspan = colSpan
        }
    }

    private fun createBodyCell(
        text: String,
        alignment: Int,
        compact: Boolean = false
    ): PdfPCell {
        val fontSize = if (compact) 8f else 12f

        return PdfPCell(Phrase(text, Font(Font.HELVETICA, fontSize))).apply {
            horizontalAlignment = alignment
            verticalAlignment = Element.ALIGN_MIDDLE
            paddingTop = 5f
            paddingBottom = 5f
            borderColor = Color(220, 226, 234)
            borderWidthBottom = 0.5f
            borderWidthTop = 0f
            borderWidthLeft = 0f
            borderWidthRight = 0f
        }
    }
}

private class ReportPageEvent : PdfPageEventHelper() {
    private var totalTemplate: PdfTemplate? = null

    override fun onOpenDocument(writer: PdfWriter, document: Document) {
        totalTemplate = writer.directContent.createTemplate(30f, 16f)
    }

    override fun onEndPage(writer: PdfWriter, document: Document) {
        val canvas = writer.directContent
        val pageText = "Pagina ${writer.pageNumber} de "
        val footerFont = Font(Font.HELVETICA, 9f, Font.NORMAL, Color.GRAY)
        val phrase = Phrase(pageText, footerFont)
        val x = (document.left() + document.right()) / 2
        val y = document.bottom() - 18f

        ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_CENTER,
            phrase,
            x,
            y,
            0f
        )

        totalTemplate?.let {
            canvas.addTemplate(it, x + 28f, y)
        }
    }

    override fun onCloseDocument(writer: PdfWriter, document: Document) {
        val template = totalTemplate ?: return
        ColumnText.showTextAligned(
            template,
            Element.ALIGN_LEFT,
            Phrase((writer.pageNumber - 1).toString(), Font(Font.HELVETICA, 9f, Font.NORMAL, Color.GRAY)),
            0f,
            0f,
            0f
        )
    }
}
