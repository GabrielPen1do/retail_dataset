package org.dataset

import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.Image as PdfImage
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
import java.awt.BasicStroke
import java.awt.Color
import java.awt.GradientPaint
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin

class PdfReportGenerator {
    fun generate(sales: List<Sales>, outputPath: String) {
        val document = Document()
        val writer = PdfWriter.getInstance(document, FileOutputStream(outputPath))
        writer.pageEvent = ReportPageEvent()
        document.open()

        addSectionHeader(
            document = document,
            writer = writer,
            title = "TABELAS DE FREQUENCIA",
            subtitle = "Distribuicoes, proporcoes e faturamento consolidado"
        )
        addTable(document, writer, SalesAnalytics.continentFrequency(sales))
        addTable(document, writer, SalesAnalytics.categoryFrequency(sales))
        addTable(document, writer, SalesAnalytics.monthlyRevenue(sales))
        addTable(document, writer, SalesAnalytics.topCountries(sales))

        addSectionHeader(
            document = document,
            writer = writer,
            title = "TABELAS CRUZADAS",
            subtitle = "Frequencias absolutas entre categorias, continentes e meses",
            newPage = true
        )
        addCrossTable(
            document = document,
            writer = writer,
            titleText = "Tabela Cruzada: Product Category x Continent",
            crossTable = SalesAnalytics.categoryByContinent(sales)
        )

        addCrossTable(
            document = document,
            writer = writer,
            titleText = "Tabela Cruzada: Continent x Month",
            crossTable = SalesAnalytics.continentByMonth(sales),
            compact = true,
            useLandscapePage = true
        )

        addCrossTable(
            document = document,
            writer = writer,
            titleText = "Tabela Cruzada: Product Category x Month",
            crossTable = SalesAnalytics.categoryByMonth(sales),
            compact = true,
            useLandscapePage = true
        )

        addSectionHeader(
            document = document,
            writer = writer,
            title = "MEDIDAS DESCRITIVAS",
            subtitle = "Resumo estatistico geral e estratificado de Quantity, UnitPrice e Total_Sale",
            newPage = true
        )
        SalesAnalytics.descriptiveStatisticSections(sales).forEach { section ->
            addTable(document, writer, section)
        }

        addSectionHeader(
            document = document,
            writer = writer,
            title = "5. GRAFICOS",
            subtitle = "Visualizacao da distribuicao de Quantity e do volume total de vendas",
            newPage = true
        )
        addHistogram(document, SalesAnalytics.quantityHistogram(sales))
        addBoxPlot(document, writer, SalesAnalytics.quantityBoxPlotByCategory(sales))
        addBarChart(document, writer, SalesAnalytics.salesVolumeByCategory(sales))
        addBarChart(document, writer, SalesAnalytics.salesVolumeByContinent(sales))
        addBarChart(document, writer, SalesAnalytics.topRevenueCountries(sales))
        addLineChart(document, writer, SalesAnalytics.monthlySalesTrend(sales))
        addPieChart(document, writer, SalesAnalytics.continentShareChart(sales))

        document.close()
    }

    private fun addSectionHeader(
        document: Document,
        writer: PdfWriter,
        title: String,
        subtitle: String,
        newPage: Boolean = false
    ) {
        if (newPage) {
            startPage(document, writer)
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

    private fun addTable(document: Document, writer: PdfWriter, section: TableSection) {
        if (section.useLandscapePage) {
            startPage(document, writer, PageSize.A4.rotate())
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
        writer: PdfWriter,
        titleText: String,
        crossTable: CrossTableData,
        compact: Boolean = false,
        useLandscapePage: Boolean = false
    ) {
        if (useLandscapePage) {
            startPage(document, writer, PageSize.A4.rotate())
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

    private fun startPage(document: Document, writer: PdfWriter, pageSize: Rectangle? = null) {
        pageSize?.let(document::setPageSize)
        if (!writer.isPageEmpty) {
            document.newPage()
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

    private fun addHistogram(document: Document, histogram: HistogramData) {
        val title = Paragraph(histogram.title, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingBefore = 6f
        title.spacingAfter = 4f
        document.add(title)

        val description = Paragraph(
            "Distribuicao de frequencias de ${histogram.variableName} com ${histogram.classCount} classes definidas pela regra de Sturges.",
            Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)
        )
        description.alignment = Element.ALIGN_LEFT
        description.spacingAfter = 6f
        document.add(description)

        val metadata = Paragraph(
            "n = ${histogram.sampleSize} | classes = ${histogram.classCount} | largura = ${histogram.classWidth}",
            Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)
        )
        metadata.alignment = Element.ALIGN_LEFT
        metadata.spacingAfter = 4f
        document.add(metadata)

        val note = Paragraph(
            "Eixo X: faixas de valores de Quantity. Eixo Y: frequencia de registros em escala logaritmica para melhorar a leitura.",
            Font(Font.HELVETICA, 9f, Font.ITALIC, Color(90, 90, 90))
        )
        note.alignment = Element.ALIGN_LEFT
        note.spacingAfter = 6f
        document.add(note)

        val summary = histogramSummary(histogram)
        val summaryParagraph = Paragraph(
            summary,
            Font(Font.HELVETICA, 9f, Font.NORMAL, Color(70, 70, 70))
        )
        summaryParagraph.alignment = Element.ALIGN_LEFT
        summaryParagraph.spacingAfter = 10f
        document.add(summaryParagraph)

        val chartImage = PdfImage.getInstance(buildHistogramImage(histogram), null)
        chartImage.alignment = Element.ALIGN_CENTER
        chartImage.scaleToFit(520f, 340f)
        document.add(chartImage)
    }

    private fun addBoxPlot(document: Document, writer: PdfWriter, boxPlot: BoxPlotData) {
        startPage(document, writer, PageSize.A4.rotate())

        val title = Paragraph(boxPlot.title, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingBefore = 6f
        title.spacingAfter = 4f
        document.add(title)

        val description = Paragraph(
            "Comparacao da distribuicao de ${boxPlot.variableName} entre as categorias de produto, destacando mediana, quartis, whiskers e outliers.",
            Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)
        )
        description.alignment = Element.ALIGN_LEFT
        description.spacingAfter = 6f
        document.add(description)

        val note = Paragraph(
            "Eixo X: Product Category. Eixo Y: Quantity em escala logaritmica. Cada caixa mostra Q1, mediana e Q3; os whiskers usam a regra de 1,5 x IQR.",
            Font(Font.HELVETICA, 9f, Font.ITALIC, Color(90, 90, 90))
        )
        note.alignment = Element.ALIGN_LEFT
        note.spacingAfter = 6f
        document.add(note)

        val summary = Paragraph(
            boxPlotSummary(boxPlot),
            Font(Font.HELVETICA, 9f, Font.NORMAL, Color(70, 70, 70))
        )
        summary.alignment = Element.ALIGN_LEFT
        summary.spacingAfter = 10f
        document.add(summary)

        val chartImage = PdfImage.getInstance(buildBoxPlotImage(boxPlot), null)
        chartImage.alignment = Element.ALIGN_CENTER
        chartImage.scaleToFit(760f, 420f)
        document.add(chartImage)
        document.setPageSize(PageSize.A4)
    }

    private fun addBarChart(document: Document, writer: PdfWriter, barChart: BarChartData) {
        startPage(document, writer, PageSize.A4.rotate())

        val title = Paragraph(barChart.title, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingBefore = 6f
        title.spacingAfter = 4f
        document.add(title)

        val description = Paragraph(
            "Comparacao do volume de vendas entre os grupos de ${barChart.categoryLabel}, medido pela soma de ${barChart.valueLabel}.",
            Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)
        )
        description.alignment = Element.ALIGN_LEFT
        description.spacingAfter = 6f
        document.add(description)

        val note = Paragraph(
            "Eixo X: ${barChart.categoryLabel}. Eixo Y: soma de ${barChart.valueLabel}. As barras estao ordenadas do maior para o menor faturamento para facilitar a comparacao.",
            Font(Font.HELVETICA, 9f, Font.ITALIC, Color(90, 90, 90))
        )
        note.alignment = Element.ALIGN_LEFT
        note.spacingAfter = 6f
        document.add(note)

        val summary = Paragraph(
            barChartSummary(barChart),
            Font(Font.HELVETICA, 9f, Font.NORMAL, Color(70, 70, 70))
        )
        summary.alignment = Element.ALIGN_LEFT
        summary.spacingAfter = 10f
        document.add(summary)

        val chartImage = PdfImage.getInstance(buildBarChartImage(barChart), null)
        chartImage.alignment = Element.ALIGN_CENTER
        chartImage.scaleToFit(760f, 420f)
        document.add(chartImage)
        document.setPageSize(PageSize.A4)
    }

    private fun addLineChart(document: Document, writer: PdfWriter, lineChart: LineChartData) {
        startPage(document, writer, PageSize.A4.rotate())

        val title = Paragraph(lineChart.title, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingBefore = 6f
        title.spacingAfter = 4f
        document.add(title)

        val description = Paragraph(
            "Evolucao das vendas ao longo dos meses, medida pela soma de ${lineChart.valueLabel}.",
            Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)
        )
        description.alignment = Element.ALIGN_LEFT
        description.spacingAfter = 6f
        document.add(description)

        val note = Paragraph(
            "Eixo X: ${lineChart.categoryLabel}. Eixo Y: ${lineChart.valueLabel} agregado. A linha conecta os totais mensais para facilitar a comparacao da tendencia das vendas ao longo do tempo.",
            Font(Font.HELVETICA, 9f, Font.ITALIC, Color(90, 90, 90))
        )
        note.alignment = Element.ALIGN_LEFT
        note.spacingAfter = 6f
        document.add(note)

        val summary = Paragraph(
            lineChartSummary(lineChart),
            Font(Font.HELVETICA, 9f, Font.NORMAL, Color(70, 70, 70))
        )
        summary.alignment = Element.ALIGN_LEFT
        summary.spacingAfter = 10f
        document.add(summary)

        val chartImage = PdfImage.getInstance(buildLineChartImage(lineChart), null)
        chartImage.alignment = Element.ALIGN_CENTER
        chartImage.scaleToFit(760f, 420f)
        document.add(chartImage)
        document.setPageSize(PageSize.A4)
    }

    private fun addPieChart(document: Document, writer: PdfWriter, pieChart: PieChartData) {
        startPage(document, writer, PageSize.A4.rotate())

        val title = Paragraph(pieChart.title, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingBefore = 6f
        title.spacingAfter = 4f
        document.add(title)

        val description = Paragraph(
            "Participacao percentual do faturamento total por continente, calculada pela soma de ${pieChart.valueLabel}.",
            Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)
        )
        description.alignment = Element.ALIGN_LEFT
        description.spacingAfter = 6f
        document.add(description)

        val note = Paragraph(
            "Cada setor representa a parcela de ${pieChart.valueLabel} de um continente sobre o total. Os rotulos externos mostram valor agregado e percentual.",
            Font(Font.HELVETICA, 9f, Font.ITALIC, Color(90, 90, 90))
        )
        note.alignment = Element.ALIGN_LEFT
        note.spacingAfter = 6f
        document.add(note)

        val summary = Paragraph(
            pieChartSummary(pieChart),
            Font(Font.HELVETICA, 9f, Font.NORMAL, Color(70, 70, 70))
        )
        summary.alignment = Element.ALIGN_LEFT
        summary.spacingAfter = 10f
        document.add(summary)

        val chartImage = PdfImage.getInstance(buildPieChartImage(pieChart), null)
        chartImage.alignment = Element.ALIGN_CENTER
        chartImage.scaleToFit(760f, 420f)
        document.add(chartImage)
        document.setPageSize(PageSize.A4)
    }

    private fun buildHistogramImage(histogram: HistogramData): BufferedImage {
        val scale = 4
        val width = 760 * scale
        val height = 460 * scale
        val marginLeft = 110 * scale
        val marginRight = 30 * scale
        val marginTop = 30 * scale
        val marginBottom = 120 * scale
        val plotWidth = width - marginLeft - marginRight
        val plotHeight = height - marginTop - marginBottom
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()

        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, width, height)
        applyQualityRenderingHints(graphics)

        val maxFrequency = histogram.bins.maxOfOrNull { it.frequency }?.coerceAtLeast(1) ?: 1
        val maxLogFrequency = ln(maxFrequency + 1.0)
        val axisColor = Color(80, 80, 80)
        val gridColor = Color(224, 229, 236)
        val barColor = Color(76, 112, 156)
        val barBorderColor = Color(35, 64, 99)
        val labelFont = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10 * scale)
        val axisFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 11 * scale)

        graphics.color = axisColor
        graphics.stroke = BasicStroke(1.5f * scale)
        graphics.drawLine(marginLeft, marginTop + plotHeight, marginLeft + plotWidth, marginTop + plotHeight)
        graphics.drawLine(marginLeft, marginTop, marginLeft, marginTop + plotHeight)

        graphics.font = labelFont
        val yTickValues = buildYTicks(maxFrequency)
        yTickValues.forEach { value ->
            val y = marginTop + plotHeight - ((ln(value + 1.0) / maxLogFrequency) * plotHeight).toInt()

            graphics.color = gridColor
            graphics.drawLine(marginLeft, y, marginLeft + plotWidth, y)

            graphics.color = axisColor
            val label = value.toString()
            val labelWidth = graphics.fontMetrics.stringWidth(label)
            graphics.drawString(label, marginLeft - labelWidth - (10 * scale), y + (4 * scale))
        }

        val barSlotWidth = plotWidth.toDouble() / histogram.bins.size
        histogram.bins.forEachIndexed { index, bin ->
            val barWidth = (barSlotWidth * 0.82).toInt().coerceAtLeast(18)
            val x = (marginLeft + index * barSlotWidth + (barSlotWidth - barWidth) / 2).toInt()
            val normalizedHeight = if (bin.frequency == 0) 0.0 else ln(bin.frequency + 1.0) / maxLogFrequency
            val barHeight = (normalizedHeight * (plotHeight - 8 * scale)).toInt().coerceAtLeast(0)
            val y = marginTop + plotHeight - barHeight

            graphics.color = barColor
            if (barHeight > 0) {
                graphics.fillRect(x, y, barWidth, barHeight)
            }
            graphics.color = barBorderColor
            graphics.drawRect(x, y, barWidth, barHeight.coerceAtLeast(1))

            if (shouldDrawXAxisLabel(index, histogram.bins.size)) {
                drawRotatedLabel(
                    graphics = graphics,
                    text = bin.label,
                    centerX = x + barWidth / 2,
                    baseY = marginTop + plotHeight + (44 * scale)
                )
            }
        }

        drawVerticalAxisLabel(
            graphics = graphics,
            text = "Frequencia (log)",
            x = 28 * scale,
            centerY = marginTop + plotHeight / 2,
            font = axisFont,
            color = axisColor
        )
        graphics.color = axisColor
        graphics.font = axisFont
        val variableLabel = histogram.variableName
        val variableLabelWidth = graphics.fontMetrics.stringWidth(variableLabel)
        graphics.drawString(
            variableLabel,
            marginLeft + (plotWidth - variableLabelWidth) / 2,
            height - (18 * scale)
        )

        graphics.dispose()
        return image
    }

    private fun buildBoxPlotImage(boxPlot: BoxPlotData): BufferedImage {
        val scale = 4
        val width = 1040 * scale
        val height = 560 * scale
        val marginLeft = 130 * scale
        val marginRight = 40 * scale
        val marginTop = 45 * scale
        val marginBottom = 180 * scale
        val plotWidth = width - marginLeft - marginRight
        val plotHeight = height - marginTop - marginBottom
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()

        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, width, height)
        applyQualityRenderingHints(graphics)

        val axisColor = Color(80, 80, 80)
        val gridColor = Color(230, 234, 240)
        val boxFill = Color(198, 210, 226)
        val boxBorder = Color(57, 88, 128)
        val medianColor = Color(168, 50, 50)
        val outlierColor = Color(76, 112, 156)
        val labelFont = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10 * scale)
        val axisFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 11 * scale)
        val outlierFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 12 * scale)
        val maxValue = boxPlot.globalMax.coerceAtLeast(1.0)
        val maxLogValue = ln(maxValue + 1.0)

        fun yFor(value: Double): Int {
            val normalized = if (value <= 0.0) 0.0 else (ln(value + 1.0) / maxLogValue).coerceIn(0.0, 1.0)
            return marginTop + plotHeight - (normalized * plotHeight).toInt()
        }

        graphics.color = axisColor
        graphics.stroke = BasicStroke(1.5f * scale)
        graphics.drawLine(marginLeft, marginTop + plotHeight, marginLeft + plotWidth, marginTop + plotHeight)
        graphics.drawLine(marginLeft, marginTop, marginLeft, marginTop + plotHeight)

        graphics.font = labelFont
        val yTicks = buildLogTicks(maxValue.toInt())
        yTicks.forEach { value ->
            val y = yFor(value.toDouble())
            graphics.color = gridColor
            graphics.drawLine(marginLeft, y, marginLeft + plotWidth, y)

            graphics.color = axisColor
            val label = value.toString()
            val labelWidth = graphics.fontMetrics.stringWidth(label)
            graphics.drawString(label, marginLeft - labelWidth - (10 * scale), y + (4 * scale))
        }

        val slotWidth = plotWidth.toDouble() / boxPlot.categories.size
        boxPlot.categories.forEachIndexed { index, category ->
            val centerX = (marginLeft + index * slotWidth + slotWidth / 2).toInt()
            val boxWidth = (slotWidth * 0.46).toInt().coerceAtLeast(42)
            val whiskerCap = (boxWidth * 0.6).toInt()

            val q1Y = yFor(category.q1)
            val q3Y = yFor(category.q3)
            val medianY = yFor(category.median)
            val lowWhiskerY = yFor(category.lowerWhisker)
            val highWhiskerY = yFor(category.upperWhisker)

            graphics.color = boxFill
            graphics.fillRect(centerX - boxWidth / 2, q3Y, boxWidth, (q1Y - q3Y).coerceAtLeast(1))
            graphics.color = boxBorder
            graphics.drawRect(centerX - boxWidth / 2, q3Y, boxWidth, (q1Y - q3Y).coerceAtLeast(1))

            graphics.color = medianColor
            graphics.stroke = BasicStroke(2.2f * scale)
            graphics.drawLine(centerX - boxWidth / 2, medianY, centerX + boxWidth / 2, medianY)

            graphics.color = boxBorder
            graphics.stroke = BasicStroke(1.5f * scale)
            graphics.drawLine(centerX, q3Y, centerX, highWhiskerY)
            graphics.drawLine(centerX, q1Y, centerX, lowWhiskerY)
            graphics.drawLine(centerX - whiskerCap / 2, highWhiskerY, centerX + whiskerCap / 2, highWhiskerY)
            graphics.drawLine(centerX - whiskerCap / 2, lowWhiskerY, centerX + whiskerCap / 2, lowWhiskerY)

            val outliersToDraw = sampleOutliers(category.outliers, 60)
            graphics.color = outlierColor
            graphics.font = outlierFont
            outliersToDraw.forEach { outlier ->
                val y = yFor(outlier)
                graphics.drawString("*", centerX - (4 * scale), y + (4 * scale))
            }

            graphics.font = labelFont
            drawRotatedLabel(
                graphics = graphics,
                text = category.label,
                centerX = centerX,
                baseY = marginTop + plotHeight + (68 * scale)
            )
        }

        drawVerticalAxisLabel(
            graphics = graphics,
            text = "${boxPlot.variableName} (log)",
            x = 30 * scale,
            centerY = marginTop + plotHeight / 2,
            font = axisFont,
            color = axisColor
        )
        graphics.color = axisColor
        graphics.font = axisFont
        val xLabelWidth = graphics.fontMetrics.stringWidth(boxPlot.categoryLabel)
        graphics.drawString(
            boxPlot.categoryLabel,
            marginLeft + (plotWidth - xLabelWidth) / 2,
            height - (20 * scale)
        )

        graphics.dispose()
        return image
    }

    private fun buildBarChartImage(barChart: BarChartData): BufferedImage {
        val scale = 4
        val width = 1040 * scale
        val height = 560 * scale
        val marginLeft = 150 * scale
        val marginRight = 60 * scale
        val marginTop = 50 * scale
        val marginBottom = 190 * scale
        val plotWidth = width - marginLeft - marginRight
        val plotHeight = height - marginTop - marginBottom
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()

        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, width, height)
        applyQualityRenderingHints(graphics)

        val axisColor = Color(80, 80, 80)
        val gridColor = Color(230, 234, 240)
        val barColor = Color(76, 112, 156)
        val barBorderColor = Color(35, 64, 99)
        val valueColor = Color(57, 88, 128)
        val labelFont = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10 * scale)
        val axisFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 11 * scale)
        val valueFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 9 * scale)
        val maxValue = barChart.items.maxOfOrNull { it.value }?.coerceAtLeast(1.0) ?: 1.0
        val axisStep = chooseMoneyTickStep(maxValue)
        val axisMaxValue = kotlin.math.ceil(maxValue / axisStep) * axisStep
        val plotMaxValue = (axisMaxValue * 1.04).coerceAtLeast(1.0)
        val yTicks = buildMoneyTicks(axisMaxValue, axisStep)

        fun yFor(value: Double): Int {
            val normalized = (value / plotMaxValue).coerceIn(0.0, 1.0)
            return marginTop + plotHeight - (normalized * plotHeight).toInt()
        }

        graphics.color = axisColor
        graphics.stroke = BasicStroke(1.5f * scale)
        graphics.drawLine(marginLeft, marginTop + plotHeight, marginLeft + plotWidth, marginTop + plotHeight)
        graphics.drawLine(marginLeft, marginTop, marginLeft, marginTop + plotHeight)

        graphics.font = labelFont
        yTicks.forEach { value ->
            val y = yFor(value)
            graphics.color = gridColor
            graphics.drawLine(marginLeft, y, marginLeft + plotWidth, y)

            graphics.color = axisColor
            val label = formatCompactMoney(value)
            val labelWidth = graphics.fontMetrics.stringWidth(label)
            graphics.drawString(label, marginLeft - labelWidth - (12 * scale), y + (4 * scale))
        }

        val slotWidth = plotWidth.toDouble() / barChart.items.size
        barChart.items.forEachIndexed { index, item ->
            val barWidth = (slotWidth * 0.58).toInt().coerceAtLeast(54)
            val x = (marginLeft + index * slotWidth + (slotWidth - barWidth) / 2).toInt()
            val y = yFor(item.value)
            val barHeight = (marginTop + plotHeight - y).coerceAtLeast(1)

            graphics.color = barColor
            graphics.fillRect(x, y, barWidth, barHeight)
            graphics.color = barBorderColor
            graphics.drawRect(x, y, barWidth, barHeight)

            graphics.font = valueFont
            graphics.color = valueColor
            val valueLabel = formatCompactMoney(item.value)
            val valueWidth = graphics.fontMetrics.stringWidth(valueLabel)
            val valueBaseline = (y - (10 * scale)).coerceAtLeast(marginTop + (24 * scale))
            graphics.drawString(
                valueLabel,
                x + (barWidth - valueWidth) / 2,
                valueBaseline
            )

            graphics.font = labelFont
            drawRotatedLabel(
                graphics = graphics,
                text = item.label,
                centerX = x + barWidth / 2,
                baseY = marginTop + plotHeight + (72 * scale)
            )
        }

        drawVerticalAxisLabel(
            graphics = graphics,
            text = "Soma de ${barChart.valueLabel}",
            x = 36 * scale,
            centerY = marginTop + plotHeight / 2,
            font = axisFont,
            color = axisColor
        )
        graphics.color = axisColor
        graphics.font = axisFont
        val xLabelWidth = graphics.fontMetrics.stringWidth(barChart.categoryLabel)
        graphics.drawString(
            barChart.categoryLabel,
            marginLeft + (plotWidth - xLabelWidth) / 2,
            height - (24 * scale)
        )

        graphics.dispose()
        return image
    }

    private fun buildLineChartImage(lineChart: LineChartData): BufferedImage {
        val scale = 4
        val width = 1040 * scale
        val height = 560 * scale
        val marginLeft = 150 * scale
        val marginRight = 60 * scale
        val marginTop = 50 * scale
        val marginBottom = 150 * scale
        val plotWidth = width - marginLeft - marginRight
        val plotHeight = height - marginTop - marginBottom
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()

        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, width, height)
        applyQualityRenderingHints(graphics)

        val axisColor = Color(80, 80, 80)
        val gridColor = Color(230, 234, 240)
        val lineColor = Color(57, 88, 128)
        val pointColor = Color(201, 72, 52)
        val fillColor = Color(57, 88, 128, 28)
        val labelFont = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10 * scale)
        val axisFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 11 * scale)
        val valueFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 9 * scale)
        val maxValue = lineChart.items.maxOfOrNull { it.value }?.coerceAtLeast(1.0) ?: 1.0
        val axisStep = chooseMoneyTickStep(maxValue)
        val axisMaxValue = kotlin.math.ceil(maxValue / axisStep) * axisStep
        val plotMaxValue = (axisMaxValue * 1.04).coerceAtLeast(1.0)
        val yTicks = buildMoneyTicks(axisMaxValue, axisStep)

        fun yFor(value: Double): Int {
            val normalized = (value / plotMaxValue).coerceIn(0.0, 1.0)
            return marginTop + plotHeight - (normalized * plotHeight).toInt()
        }

        graphics.color = axisColor
        graphics.stroke = BasicStroke(1.5f * scale)
        graphics.drawLine(marginLeft, marginTop + plotHeight, marginLeft + plotWidth, marginTop + plotHeight)
        graphics.drawLine(marginLeft, marginTop, marginLeft, marginTop + plotHeight)

        graphics.font = labelFont
        yTicks.forEach { value ->
            val y = yFor(value)
            graphics.color = gridColor
            graphics.drawLine(marginLeft, y, marginLeft + plotWidth, y)

            graphics.color = axisColor
            val label = formatCompactMoney(value)
            val labelWidth = graphics.fontMetrics.stringWidth(label)
            graphics.drawString(label, marginLeft - labelWidth - (12 * scale), y + (4 * scale))
        }

        val itemCount = lineChart.items.size.coerceAtLeast(2)
        val xStep = if (lineChart.items.size <= 1) 0.0 else plotWidth.toDouble() / (lineChart.items.size - 1)
        val points = lineChart.items.mapIndexed { index, item ->
            val x = (marginLeft + index * xStep).toInt()
            val y = yFor(item.value)
            Triple(x, y, item)
        }

        if (points.size > 1) {
            val xPoints = points.map { it.first }.toIntArray()
            val yPoints = points.map { it.second }.toIntArray() + intArrayOf(marginTop + plotHeight, marginTop + plotHeight)
            val filledXPoints = xPoints + intArrayOf(points.last().first, points.first().first)
            graphics.color = fillColor
            graphics.fillPolygon(filledXPoints, yPoints, filledXPoints.size)
        }

        graphics.color = lineColor
        graphics.stroke = BasicStroke(2.4f * scale, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        points.zipWithNext { current, next ->
            graphics.drawLine(current.first, current.second, next.first, next.second)
        }

        points.forEachIndexed { index, (x, y, item) ->
            graphics.color = pointColor
            graphics.fillOval(x - (6 * scale), y - (6 * scale), 12 * scale, 12 * scale)
            graphics.color = lineColor
            graphics.drawOval(x - (6 * scale), y - (6 * scale), 12 * scale, 12 * scale)

            graphics.font = valueFont
            graphics.color = lineColor
            val valueLabel = formatCompactMoney(item.value)
            val valueWidth = graphics.fontMetrics.stringWidth(valueLabel)
            val verticalOffset = when {
                index == 0 || index == points.lastIndex -> 38 * scale
                index == points.lastIndex - 1 -> 32 * scale
                index % 2 == 0 -> 18 * scale
                else -> 30 * scale
            }
            val baseline = (y - verticalOffset).coerceAtLeast(marginTop + (28 * scale))
            val labelX = when (index) {
                0 -> x + (10 * scale)
                points.lastIndex - 1 -> x - valueWidth / 2 + (6 * scale)
                points.lastIndex -> x - ((valueWidth * 2) / 3)
                else -> x - valueWidth / 2
            }
            graphics.drawString(valueLabel, labelX, baseline)

            graphics.font = labelFont
            graphics.color = axisColor
            val labelWidth = graphics.fontMetrics.stringWidth(item.label)
            graphics.drawString(item.label, x - labelWidth / 2, marginTop + plotHeight + (32 * scale))
        }

        drawVerticalAxisLabel(
            graphics = graphics,
            text = "Soma de ${lineChart.valueLabel}",
            x = 36 * scale,
            centerY = marginTop + plotHeight / 2,
            font = axisFont,
            color = axisColor
        )
        graphics.color = axisColor
        graphics.font = axisFont
        val xLabelWidth = graphics.fontMetrics.stringWidth(lineChart.categoryLabel)
        graphics.drawString(
            lineChart.categoryLabel,
            marginLeft + (plotWidth - xLabelWidth) / 2,
            height - (24 * scale)
        )

        graphics.dispose()
        return image
    }

    private fun buildPieChartImage(pieChart: PieChartData): BufferedImage {
        val scale = 4
        val width = 1040 * scale
        val height = 560 * scale
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()

        graphics.color = Color.WHITE
        graphics.fillRect(0, 0, width, height)
        applyQualityRenderingHints(graphics)

        val frameX = 36 * scale
        val frameY = 28 * scale
        val frameWidth = 968 * scale
        val frameHeight = 476 * scale
        val pieCenterX = 345 * scale
        val pieCenterY = 218 * scale
        val pieWidth = 388 * scale
        val pieHeight = 152 * scale
        val pieDepth = 30 * scale
        val panelX = 648 * scale
        val panelY = 112 * scale
        val panelWidth = 282 * scale
        val panelHeight = 250 * scale
        val legendX = 66 * scale
        val legendY = 388 * scale
        val legendWidth = 860 * scale
        val legendHeight = 76 * scale

        val sliceColors = listOf(
            Color(76, 112, 156),
            Color(201, 72, 52),
            Color(126, 164, 86),
            Color(134, 91, 176),
            Color(88, 154, 186),
            Color(229, 170, 56)
        )

        graphics.paint = GradientPaint(
            0f,
            0f,
            Color(253, 253, 253),
            0f,
            height.toFloat(),
            Color(241, 241, 241)
        )
        graphics.fillRect(0, 0, width, height)

        graphics.color = Color(188, 201, 218)
        graphics.stroke = BasicStroke(1.2f * scale)
        graphics.drawRect(frameX, frameY, frameWidth, frameHeight)

        val startAngles = mutableListOf<Double>()
        val arcAngles = mutableListOf<Double>()
        var cumulativeAngle = 0.0
        pieChart.items.forEach { item ->
            startAngles += cumulativeAngle
            val angle = if (pieChart.totalValue == 0.0) 0.0 else (item.value / pieChart.totalValue) * 360.0
            arcAngles += angle
            cumulativeAngle += angle
        }

        for (layer in pieDepth downTo 1) {
            pieChart.items.forEachIndexed { index, _ ->
                val startAngle = startAngles[index]
                val arcAngle = arcAngles[index]
                if (arcAngle <= 0.0) return@forEachIndexed

                graphics.color = darken(sliceColors[index % sliceColors.size], 0.34)
                graphics.fillArc(
                    pieCenterX - pieWidth / 2,
                    pieCenterY - pieHeight / 2 + layer,
                    pieWidth,
                    pieHeight,
                    startAngle.roundToInt(),
                    arcAngle.roundToInt()
                )
            }
        }

        pieChart.items.forEachIndexed { index, _ ->
            val startAngle = startAngles[index]
            val arcAngle = arcAngles[index]
            if (arcAngle <= 0.0) return@forEachIndexed

            graphics.color = sliceColors[index % sliceColors.size]
            graphics.fillArc(
                pieCenterX - pieWidth / 2,
                pieCenterY - pieHeight / 2,
                pieWidth,
                pieHeight,
                startAngle.roundToInt(),
                arcAngle.roundToInt()
            )

            graphics.color = Color(76, 112, 156)
            graphics.stroke = BasicStroke(1.4f * scale)
            graphics.drawArc(
                pieCenterX - pieWidth / 2,
                pieCenterY - pieHeight / 2,
                pieWidth,
                pieHeight,
                startAngle.roundToInt(),
                arcAngle.roundToInt()
            )
        }

        val valueFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 14 * scale)
        val percentFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 12 * scale)
        val legendFont = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11 * scale)
        val panelTitleFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 12 * scale)
        val panelLabelFont = java.awt.Font("SansSerif", java.awt.Font.BOLD, 11 * scale)
        val panelValueFont = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10 * scale)

        data class PieLabel(
            val index: Int,
            val item: PieChartItem,
            val anchorX: Int,
            val anchorY: Int,
            val side: Int,
            val naturalY: Int
        )

        val rawLabels = pieChart.items.mapIndexedNotNull { index, item ->
            val angle = arcAngles[index]
            if (angle <= 0.0) return@mapIndexedNotNull null

            val percentage = if (pieChart.totalValue == 0.0) 0.0 else (item.value / pieChart.totalValue) * 100
            if (index != 0 && percentage < 4.0) return@mapIndexedNotNull null

            val midAngleDegrees = startAngles[index] + (angle / 2.0)
            val radians = Math.toRadians(-midAngleDegrees)
            val anchorX = (pieCenterX + cos(radians) * (pieWidth * 0.53)).roundToInt()
            val anchorY = (pieCenterY + sin(radians) * (pieHeight * 0.70)).roundToInt()
            val side = if (cos(radians) >= 0) 1 else -1
            val naturalY = (pieCenterY + sin(radians) * (pieHeight * 0.98)).roundToInt()

            PieLabel(
                index = index,
                item = item,
                anchorX = anchorX,
                anchorY = anchorY,
                side = side,
                naturalY = naturalY
            )
        }

        val minSpacing = 34 * scale
        val topBound = frameY + (88 * scale)
        val bottomBound = legendY - (42 * scale)

        fun layoutLabels(labels: List<PieLabel>): List<Pair<PieLabel, Int>> {
            if (labels.isEmpty()) return emptyList()

            val sorted = labels.sortedBy { it.naturalY }
            val adjusted = MutableList(sorted.size) { 0 }
            sorted.forEachIndexed { i, label ->
                adjusted[i] = if (i == 0) {
                    label.naturalY.coerceAtLeast(topBound)
                } else {
                    maxOf(label.naturalY, adjusted[i - 1] + minSpacing)
                }
            }

            if (adjusted.last() > bottomBound) {
                adjusted[adjusted.lastIndex] = bottomBound
                for (i in adjusted.lastIndex - 1 downTo 0) {
                    adjusted[i] = minOf(adjusted[i], adjusted[i + 1] - minSpacing)
                }
            }

            if (adjusted.first() < topBound) {
                adjusted[0] = topBound
                for (i in 1 until adjusted.size) {
                    adjusted[i] = maxOf(adjusted[i], adjusted[i - 1] + minSpacing)
                }
            }

            return sorted.zip(adjusted)
        }

        val leftLabels = layoutLabels(rawLabels.filter { it.side < 0 })
        val rightLabels = layoutLabels(rawLabels.filter { it.side > 0 })

        fun drawLabels(placedLabels: List<Pair<PieLabel, Int>>, isRightSide: Boolean) {
            placedLabels.forEach { (label, targetY) ->
                val elbowX = if (isRightSide) pieCenterX + (pieWidth / 2) + (26 * scale) else pieCenterX - (pieWidth / 2) - (26 * scale)
                val baseTextX = if (isRightSide) elbowX + (14 * scale) else elbowX - (134 * scale)
                val minLeftTextX = frameX + (24 * scale)
                val textX = if (isRightSide) baseTextX else maxOf(baseTextX, minLeftTextX)
                val lineStopX = if (isRightSide) textX - (10 * scale) else textX + (116 * scale)

                graphics.color = Color(110, 110, 110)
                graphics.drawLine(label.anchorX, label.anchorY, elbowX, targetY)
                graphics.drawLine(elbowX, targetY, lineStopX, targetY)

                val percentage = if (pieChart.totalValue == 0.0) 0.0 else (label.item.value / pieChart.totalValue) * 100
                val valueLabel = formatPieValue(label.item.value)
                val percentLabel = "(${String.format("%.1f", percentage)}%)"

                graphics.color = Color.BLACK
                graphics.font = valueFont
                graphics.drawString(valueLabel, textX, targetY - (8 * scale))
                graphics.font = percentFont
                graphics.drawString(percentLabel, textX, targetY + (16 * scale))
            }
        }

        drawLabels(leftLabels, isRightSide = false)
        drawLabels(rightLabels, isRightSide = true)

        graphics.color = Color(245, 248, 252)
        graphics.fillRect(panelX, panelY, panelWidth, panelHeight)
        graphics.color = Color(188, 201, 218)
        graphics.drawRect(panelX, panelY, panelWidth, panelHeight)

        graphics.color = Color(230, 237, 246)
        graphics.fillRect(panelX, panelY, panelWidth, 34 * scale)

        graphics.color = Color(35, 64, 99)
        graphics.font = panelTitleFont
        graphics.drawString("Participacao por continente", panelX + (18 * scale), panelY + (26 * scale))

        pieChart.items.forEachIndexed { index, item ->
            val rowY = panelY + (54 * scale) + index * (32 * scale)
            val percentage = if (pieChart.totalValue == 0.0) 0.0 else (item.value / pieChart.totalValue) * 100
            val swatchX = panelX + (18 * scale)

            graphics.color = sliceColors[index % sliceColors.size]
            graphics.fillRect(swatchX, rowY - (10 * scale), 12 * scale, 12 * scale)
            graphics.color = Color(60, 60, 60)
            graphics.drawRect(swatchX, rowY - (10 * scale), 12 * scale, 12 * scale)

            graphics.font = panelLabelFont
            graphics.drawString(item.label, swatchX + (18 * scale), rowY)

            graphics.font = panelValueFont
            val detail = "${String.format("%.1f", percentage)}%  |  ${formatPieValue(item.value)}"
            graphics.drawString(detail, panelX + (150 * scale), rowY)
        }

        graphics.color = Color(245, 248, 252)
        graphics.fillRect(legendX, legendY, legendWidth, legendHeight)
        graphics.color = Color(188, 201, 218)
        graphics.drawRect(legendX, legendY, legendWidth, legendHeight)
        graphics.font = legendFont

        val legendStartY = legendY + (26 * scale)
        pieChart.items.forEachIndexed { index, item ->
            val column = index / 2
            val row = index % 2
            val rowY = legendStartY + row * (24 * scale)
            val cellX = legendX + (54 * scale) + column * (250 * scale)

            graphics.color = sliceColors[index % sliceColors.size]
            graphics.fillRect(cellX, rowY - (10 * scale), 12 * scale, 12 * scale)
            graphics.color = Color(60, 60, 60)
            graphics.drawRect(cellX, rowY - (10 * scale), 12 * scale, 12 * scale)
            graphics.drawString(item.label, cellX + (18 * scale), rowY)
        }

        val highestShare = pieChart.items.firstOrNull()?.let { item ->
            if (pieChart.totalValue == 0.0) 0.0 else (item.value / pieChart.totalValue) * 100
        } ?: 0.0
        if (highestShare >= 90.0) {
            graphics.color = Color(85, 98, 117)
            graphics.font = java.awt.Font("SansSerif", java.awt.Font.ITALIC, 9 * scale)
            graphics.drawString(
                "Observacao: fatias abaixo de 1% podem ficar quase imperceptiveis na pizza; use o painel lateral para comparacao detalhada.",
                frameX + (26 * scale),
                frameY + frameHeight - (14 * scale)
            )
        }

        graphics.dispose()
        return image
    }

    private fun boxPlotSummary(boxPlot: BoxPlotData): String {
        val highestMedian = boxPlot.categories.maxByOrNull { it.median }
        val largestIqr = boxPlot.categories.maxByOrNull { it.iqr }

        val parts = mutableListOf<String>()
        highestMedian?.let {
            parts += "Maior mediana em ${it.label} (${String.format("%.2f", it.median)})"
        }
        largestIqr?.let {
            parts += "maior dispersao interquartil em ${it.label} (IQR = ${String.format("%.2f", it.iqr)})"
        }

        return parts.joinToString(". ", postfix = ".")
    }

    private fun barChartSummary(barChart: BarChartData): String {
        val topCategory = barChart.items.firstOrNull()
        val bottomCategory = barChart.items.lastOrNull()
        val topShare = if (barChart.totalValue == 0.0 || topCategory == null) {
            0.0
        } else {
            (topCategory.value / barChart.totalValue) * 100
        }

        val parts = mutableListOf<String>()
        topCategory?.let {
            parts += "Maior faturamento em ${it.label} (${String.format("%.2f", it.value)}; ${String.format("%.2f", topShare)}% do total exibido)"
        }
        bottomCategory?.takeIf { it.label != topCategory?.label }?.let {
            parts += "menor faturamento em ${it.label} (${String.format("%.2f", it.value)})"
        }

        return parts.joinToString(". ", postfix = ".")
    }

    private fun lineChartSummary(lineChart: LineChartData): String {
        val highest = lineChart.items.maxByOrNull { it.value }
        val lowest = lineChart.items.minByOrNull { it.value }
        val first = lineChart.items.firstOrNull()
        val last = lineChart.items.lastOrNull()

        val parts = mutableListOf<String>()
        highest?.let {
            parts += "Pico de faturamento em ${it.label} (${String.format("%.2f", it.value)})"
        }
        lowest?.takeIf { it.label != highest?.label }?.let {
            parts += "menor faturamento em ${it.label} (${String.format("%.2f", it.value)})"
        }
        if (first != null && last != null && first.label != last.label) {
            val change = last.value - first.value
            val direction = if (change >= 0) "crescimento" else "queda"
            val percentage = if (first.value == 0.0) 0.0 else (kotlin.math.abs(change) / first.value) * 100
            val directionLabel = direction.replaceFirstChar { it.uppercase() }
            parts += "$directionLabel de ${String.format("%.2f", percentage)}% entre ${first.label} e ${last.label}"
        }

        return parts.joinToString(". ", postfix = ".")
    }

    private fun pieChartSummary(pieChart: PieChartData): String {
        val highest = pieChart.items.maxByOrNull { it.value }
        val lowest = pieChart.items.minByOrNull { it.value }

        val parts = mutableListOf<String>()
        highest?.let {
            val share = if (pieChart.totalValue == 0.0) 0.0 else (it.value / pieChart.totalValue) * 100
            parts += "Maior participacao em ${it.label} (${String.format("%.2f", it.value)}; ${String.format("%.2f", share)}% do total)"
        }
        lowest?.takeIf { it.label != highest?.label }?.let {
            val share = if (pieChart.totalValue == 0.0) 0.0 else (it.value / pieChart.totalValue) * 100
            parts += "menor participacao em ${it.label} (${String.format("%.2f", it.value)}; ${String.format("%.2f", share)}%)"
        }

        return parts.joinToString(". ", postfix = ".")
    }

    private fun sampleOutliers(outliers: List<Double>, maxPoints: Int): List<Double> {
        if (outliers.size <= maxPoints) return outliers

        val step = outliers.size.toDouble() / maxPoints
        return buildList(maxPoints) {
            var index = 0.0
            repeat(maxPoints) {
                add(outliers[index.toInt().coerceAtMost(outliers.lastIndex)])
                index += step
            }
        }
    }

    private fun buildLogTicks(maxValue: Int): List<Int> {
        if (maxValue <= 1) return listOf(0, 1)

        val ticks = linkedSetOf(0, 1, 2, 5)
        var base = 10
        while (base <= maxValue) {
            ticks.add(base)
            ticks.add(base * 2)
            ticks.add(base * 5)
            base *= 10
        }
        return ticks.filter { it <= maxValue }.sorted().distinct()
    }

    private fun buildMoneyTicks(axisMaxValue: Double, step: Double): List<Double> {
        if (axisMaxValue <= 0.0 || step <= 0.0) return listOf(0.0, 1.0)

        val ticks = mutableListOf<Double>()
        var current = 0.0
        while (current <= axisMaxValue + (step * 0.001)) {
            ticks += current
            current += step
        }
        return ticks.distinct().sorted()
    }

    private fun chooseMoneyTickStep(maxValue: Double): Double {
        if (maxValue <= 0.0) return 1.0

        val roughStep = maxValue / 5.0
        val magnitude = Math.pow(10.0, kotlin.math.floor(kotlin.math.log10(roughStep)))
        val normalized = roughStep / magnitude
        return when {
            normalized <= 1.0 -> 1.0 * magnitude
            normalized <= 2.0 -> 2.0 * magnitude
            normalized <= 5.0 -> 5.0 * magnitude
            else -> 10.0 * magnitude
        }
    }

    private fun histogramSummary(histogram: HistogramData): String {
        val total = histogram.sampleSize.toDouble()
        val firstBin = histogram.bins.first()
        val firstShare = if (total == 0.0) 0.0 else (firstBin.frequency / total) * 100
        val nonZeroBins = histogram.bins.filter { it.frequency > 0 }
        val tailSummary = nonZeroBins
            .drop(1)
            .takeLast(3)
            .joinToString(" | ") { "${it.label}: ${it.frequency}" }
            .ifBlank { "demais classes sem ocorrencias relevantes" }

        return "Maior concentracao na classe ${firstBin.label}, com ${firstBin.frequency} registros (${String.format("%.2f", firstShare)}%). Outras classes com ocorrencias: $tailSummary."
    }

    private fun buildYTicks(maxFrequency: Int): List<Int> {
        if (maxFrequency <= 1) return listOf(0, 1)

        val ticks = linkedSetOf(0, 1)
        var current = 10
        while (current < maxFrequency) {
            ticks.add(current)
            current *= 10
        }
        ticks.add(maxFrequency)
        return ticks.toList().sorted()
    }

    private fun shouldDrawXAxisLabel(index: Int, totalBins: Int): Boolean {
        if (totalBins <= 8) return true
        if (index == 0 || index == totalBins - 1) return true
        return index % 2 == 0
    }

    private fun drawRotatedLabel(
        graphics: Graphics2D,
        text: String,
        centerX: Int,
        baseY: Int
    ) {
        val originalTransform = graphics.transform
        graphics.color = Color.DARK_GRAY
        graphics.rotate(-Math.PI / 3.8, centerX.toDouble(), baseY.toDouble())
        graphics.drawString(text, centerX - graphics.fontMetrics.stringWidth(text) / 2, baseY)
        graphics.transform = originalTransform
    }

    private fun formatCompactMoney(value: Double): String =
        when {
            value >= 1_000_000_000 -> String.format("%.1fB", value / 1_000_000_000.0)
            value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000.0)
            value >= 1_000 -> String.format("%.0fk", value / 1_000.0)
            else -> String.format("%.0f", value)
        }

    private fun darken(color: Color, factor: Double): Color {
        val clampedFactor = factor.coerceIn(0.0, 1.0)
        return Color(
            (color.red * (1 - clampedFactor)).roundToInt().coerceIn(0, 255),
            (color.green * (1 - clampedFactor)).roundToInt().coerceIn(0, 255),
            (color.blue * (1 - clampedFactor)).roundToInt().coerceIn(0, 255)
        )
    }

    private fun formatPieValue(value: Double): String {
        val rounded = value.roundToInt()
        return "%,d".format(rounded).replace(',', '.')
    }

    private fun drawVerticalAxisLabel(
        graphics: Graphics2D,
        text: String,
        x: Int,
        centerY: Int,
        font: java.awt.Font,
        color: Color
    ) {
        val originalTransform = graphics.transform
        graphics.font = font
        graphics.color = color
        graphics.rotate(-Math.PI / 2, x.toDouble(), centerY.toDouble())
        graphics.drawString(text, x - graphics.fontMetrics.stringWidth(text) / 2, centerY)
        graphics.transform = originalTransform
    }

    private fun applyQualityRenderingHints(graphics: Graphics2D) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB)
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
        graphics.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY)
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
