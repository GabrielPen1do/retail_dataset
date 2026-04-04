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
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.FileOutputStream
import kotlin.math.ln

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

        addSectionHeader(
            document = document,
            title = "5. GRAFICOS",
            subtitle = "Visualizacao da distribuicao da variavel Quantity por meio de histograma",
            newPage = true
        )
        addHistogram(document, SalesAnalytics.quantityHistogram(sales))
        addBoxPlot(document, SalesAnalytics.quantityBoxPlotByCategory(sales))
        addBarChart(document, SalesAnalytics.salesVolumeByCategory(sales))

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
        document.add(Paragraph(" "))
    }

    private fun addBoxPlot(document: Document, boxPlot: BoxPlotData) {
        document.setPageSize(PageSize.A4.rotate())
        document.newPage()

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
        document.add(Paragraph(" "))
        document.setPageSize(PageSize.A4)
    }

    private fun addBarChart(document: Document, barChart: BarChartData) {
        document.setPageSize(PageSize.A4.rotate())
        document.newPage()

        val title = Paragraph(barChart.title, Font(Font.HELVETICA, 13f, Font.BOLD, Color(35, 64, 99)))
        title.alignment = Element.ALIGN_LEFT
        title.spacingBefore = 6f
        title.spacingAfter = 4f
        document.add(title)

        val description = Paragraph(
            "Comparacao do volume de vendas entre as categorias de produto, medido pela soma de ${barChart.valueLabel}.",
            Font(Font.HELVETICA, 10f, Font.NORMAL, Color.DARK_GRAY)
        )
        description.alignment = Element.ALIGN_LEFT
        description.spacingAfter = 6f
        document.add(description)

        val note = Paragraph(
            "Eixo X: Product Category. Eixo Y: soma de Total_Sale. As barras estao ordenadas do maior para o menor faturamento para facilitar a comparacao.",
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
        document.add(Paragraph(" "))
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
        val plotMaxValue = (maxValue * 1.12).coerceAtLeast(1.0)
        val yTicks = buildMoneyTicks(maxValue)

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
            parts += "Maior faturamento em ${it.label} (${String.format("%.2f", it.value)}; ${String.format("%.2f", topShare)}% do total)"
        }
        bottomCategory?.takeIf { it.label != topCategory?.label }?.let {
            parts += "menor faturamento em ${it.label} (${String.format("%.2f", it.value)})"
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

    private fun buildMoneyTicks(maxValue: Double): List<Double> {
        if (maxValue <= 0.0) return listOf(0.0, 1.0)

        val roughStep = maxValue / 5.0
        val magnitude = Math.pow(10.0, kotlin.math.floor(kotlin.math.log10(roughStep)))
        val normalized = roughStep / magnitude
        val step = when {
            normalized <= 1.0 -> 1.0 * magnitude
            normalized <= 2.0 -> 2.0 * magnitude
            normalized <= 5.0 -> 5.0 * magnitude
            else -> 10.0 * magnitude
        }

        val ticks = mutableListOf(0.0)
        var current = step
        while (current < maxValue) {
            ticks += current
            current += step
        }
        ticks += maxValue
        return ticks.distinct().sorted()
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
