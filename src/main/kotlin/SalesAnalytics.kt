package org.dataset

object SalesAnalytics {
    fun descriptiveStatisticSections(sales: List<Sales>): List<TableSection> =
        listOf(
            singleVariableDescriptiveSection("Medidas Descritivas - Quantity", sales.map { it.quantity.toDouble() }),
            singleVariableDescriptiveSection("Medidas Descritivas - UnitPrice", sales.map { it.unitPrice }),
            singleVariableDescriptiveSection("Medidas Descritivas - Total_Sale", sales.map { it.totalSale }),
            stratifiedDescriptiveSection(
                title = "Medidas Descritivas - Total_Sale por Continent",
                groupLabel = "Continent",
                groupedValues = sales.groupBy { it.continent }.mapValues { (_, group) -> group.map { it.totalSale } }
            ),
            stratifiedDescriptiveSection(
                title = "Medidas Descritivas - Total_Sale por Product_Category",
                groupLabel = "Product_Category",
                groupedValues = sales.groupBy { it.productCategory }.mapValues { (_, group) -> group.map { it.totalSale } }
            )
        )

    fun continentFrequency(sales: List<Sales>): TableSection =
        frequencySection(
            title = "Frequencia por Continente",
            headers = listOf("Continente", "Freq.", "%"),
            frequencies = sales.groupingBy { it.continent }.eachCount(),
            total = sales.size
        )

    fun categoryFrequency(sales: List<Sales>): TableSection =
        frequencySection(
            title = "Frequencia por Categoria",
            headers = listOf("Categoria", "Freq.", "%"),
            frequencies = sales.groupingBy { it.productCategory }.eachCount(),
            total = sales.size
        )

    fun topCountries(sales: List<Sales>, limit: Int = 10): TableSection {
        val totalTransactions = sales.size
        val rows = sales
            .groupingBy { it.country }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { (country, count) ->
                listOf(
                    country,
                    count.toString(),
                    PercentageFormatter.format(count, totalTransactions)
                )
            }

        return TableSection(
            title = "Frequencia por Country",
            headers = listOf("Country", "Freq.", "%"),
            rows = rows
        )
    }

    fun monthlyRevenue(sales: List<Sales>): TableSection {
        val totalRevenue = sales.sumOf { it.totalSale }
        val monthlyTotals = sales
            .groupBy { it.month }
            .mapValues { (_, monthlySales) -> monthlySales.sumOf { it.totalSale } }
            .toSortedMap(compareBy { MonthFormatter.sortKey(it) })

        val rows = monthlyTotals.map { (month, revenue) ->
            listOf(
                MonthFormatter.display(month),
                NumberFormatter.money(revenue),
                PercentageFormatter.format(revenue, totalRevenue)
            )
        }

        return TableSection(
            title = "Faturamento por Mes",
            headers = listOf("Mes", "Faturamento", "%"),
            rows = rows + listOf(
                listOf("Total", NumberFormatter.money(totalRevenue), "100,00%")
            )
        )
    }

    fun categoryByContinent(sales: List<Sales>): CrossTableData =
        buildCrossTable(
            sales = sales,
            rowSelector = { it.productCategory },
            columnSelector = { it.continent },
            rowHeader = "Product Category",
            columnGroupHeader = "Continent"
        )

    fun continentByMonth(sales: List<Sales>): CrossTableData =
        buildCrossTable(
            sales = sales,
            rowSelector = { it.continent },
            columnSelector = { it.month },
            rowHeader = "Continent",
            columnGroupHeader = "Month",
            columnComparator = compareBy(MonthFormatter::sortKey),
            displayColumn = MonthFormatter::display
        )

    fun categoryByMonth(sales: List<Sales>): CrossTableData =
        buildCrossTable(
            sales = sales,
            rowSelector = { it.productCategory },
            columnSelector = { it.month },
            rowHeader = "Product Category",
            columnGroupHeader = "Month",
            columnComparator = compareBy(MonthFormatter::sortKey),
            displayColumn = MonthFormatter::display
        )

    private fun frequencySection(
        title: String,
        headers: List<String>,
        frequencies: Map<String, Int>,
        total: Int
    ): TableSection {
        val rows = frequencies
            .entries
            .sortedByDescending { it.value }
            .map { (label, count) ->
                listOf(label, count.toString(), PercentageFormatter.format(count, total))
            }

        return TableSection(title = title, headers = headers, rows = rows)
    }

    private fun singleVariableDescriptiveSection(
        title: String,
        values: List<Double>
    ): TableSection {
        val stats = DescriptiveStatsCalculator.calculate(values)

        return TableSection(
            title = title,
            headers = listOf("Medida", "Valor"),
            rows = stats.toMeasureRows()
        )
    }

    private fun stratifiedDescriptiveSection(
        title: String,
        groupLabel: String,
        groupedValues: Map<String, List<Double>>
    ): TableSection {
        val rows = groupedValues
            .toSortedMap()
            .map { (group, values) ->
                listOf(group) + DescriptiveStatsCalculator.calculate(values).toValueColumns()
            }

        return TableSection(
            title = title,
            headers = listOf(groupLabel) + DESCRIPTIVE_HEADERS,
            rows = rows,
            compact = true,
            useLandscapePage = true
        )
    }

    private fun buildCrossTable(
        sales: List<Sales>,
        rowSelector: (Sales) -> String,
        columnSelector: (Sales) -> String,
        rowHeader: String,
        columnGroupHeader: String,
        columnComparator: Comparator<String> = compareBy { it },
        displayColumn: (String) -> String = { it }
    ): CrossTableData {
        val rowLabels = sales.map(rowSelector).distinct().sorted()
        val rawColumnLabels = sales.map(columnSelector).distinct().sortedWith(columnComparator)
        val displayColumns = rawColumnLabels.map(displayColumn)
        val groupedCounts = sales.groupingBy {
            rowSelector(it) to displayColumn(columnSelector(it))
        }.eachCount()
        val totalCount = sales.size

        val rows = rowLabels.map { rowLabel ->
            val counts = displayColumns.map { columnLabel ->
                groupedCounts[rowLabel to columnLabel] ?: 0
            }
            val rowTotal = counts.sum()
            listOf(rowLabel) + counts.map(Int::toString) + rowTotal.toString()
        }

        val totalRow = listOf("Total") + displayColumns.map { columnLabel ->
            val columnTotal = rowLabels.sumOf { rowLabel ->
                groupedCounts[rowLabel to columnLabel] ?: 0
            }

            columnTotal.toString()
        } + totalCount.toString()

        return CrossTableData(
            rowHeader = rowHeader,
            columnGroupHeader = columnGroupHeader,
            columnHeaders = displayColumns,
            rows = rows + listOf(totalRow)
        )
    }
}

data class TableSection(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val compact: Boolean = false,
    val useLandscapePage: Boolean = false
)

data class CrossTableData(
    val rowHeader: String,
    val columnGroupHeader: String,
    val columnHeaders: List<String>,
    val rows: List<List<String>>
)

private object PercentageFormatter {
    fun format(value: Int, total: Int): String {
        if (total == 0) return "0,00%"
        return format(value.toDouble(), total.toDouble())
    }

    fun format(value: Double, total: Double): String {
        if (total == 0.0) return "0,00%"
        return "%.2f%%".format((value / total) * 100)
    }
}

private object NumberFormatter {
    fun money(value: Double): String = "%.2f".format(value)

    fun decimal(value: Double): String = "%.2f".format(value)
}

private object MonthFormatter {
    private val months = mapOf(
        "1" to "Jan",
        "2" to "Fev",
        "3" to "Mar",
        "4" to "Abr",
        "5" to "Mai",
        "6" to "Jun",
        "7" to "Jul",
        "8" to "Ago",
        "9" to "Set",
        "10" to "Out",
        "11" to "Nov",
        "12" to "Dez"
    )

    fun display(month: String): String = months[month] ?: month

    fun sortKey(month: String): Int = month.toIntOrNull() ?: Int.MAX_VALUE
}

private data class DescriptiveStats(
    val mean: Double,
    val median: Double,
    val mode: String,
    val min: Double,
    val max: Double,
    val range: Double,
    val variance: Double,
    val standardDeviation: Double,
    val coefficientOfVariation: String,
    val q1: Double,
    val q2: Double,
    val q3: Double,
    val iqr: Double
) {
    fun toMeasureRows(): List<List<String>> = listOf(
        listOf("Media", NumberFormatter.decimal(mean)),
        listOf("Mediana", NumberFormatter.decimal(median)),
        listOf("Moda", mode),
        listOf("Minimo", NumberFormatter.decimal(min)),
        listOf("Maximo", NumberFormatter.decimal(max)),
        listOf("Amplitude", NumberFormatter.decimal(range)),
        listOf("Variancia", NumberFormatter.decimal(variance)),
        listOf("Desvio padrao", NumberFormatter.decimal(standardDeviation)),
        listOf("Coeficiente de variacao", coefficientOfVariation),
        listOf("Q1", NumberFormatter.decimal(q1)),
        listOf("Q2", NumberFormatter.decimal(q2)),
        listOf("Q3", NumberFormatter.decimal(q3)),
        listOf("IQR", NumberFormatter.decimal(iqr))
    )

    fun toValueColumns(): List<String> = listOf(
        NumberFormatter.decimal(mean),
        NumberFormatter.decimal(median),
        mode,
        NumberFormatter.decimal(min),
        NumberFormatter.decimal(max),
        NumberFormatter.decimal(range),
        NumberFormatter.decimal(variance),
        NumberFormatter.decimal(standardDeviation),
        coefficientOfVariation,
        NumberFormatter.decimal(q1),
        NumberFormatter.decimal(q2),
        NumberFormatter.decimal(q3),
        NumberFormatter.decimal(iqr)
    )
}

private object DescriptiveStatsCalculator {
    fun calculate(values: List<Double>): DescriptiveStats {
        require(values.isNotEmpty()) { "Nao e possivel calcular medidas descritivas de uma lista vazia." }

        val sortedValues = values.sorted()
        val mean = sortedValues.average()
        val medianValue = median(sortedValues)
        val variance = sortedValues.sumOf { (it - mean) * (it - mean) } / sortedValues.size
        val standardDeviation = kotlin.math.sqrt(variance)
        val lowerHalf = sortedValues.take(sortedValues.size / 2)
        val upperHalf = sortedValues.takeLast(sortedValues.size / 2)
        val q1 = if (sortedValues.size == 1) sortedValues.first() else median(lowerHalf)
        val q2 = medianValue
        val q3 = if (sortedValues.size == 1) sortedValues.first() else median(upperHalf)

        return DescriptiveStats(
            mean = mean,
            median = medianValue,
            mode = mode(sortedValues),
            min = sortedValues.first(),
            max = sortedValues.last(),
            range = sortedValues.last() - sortedValues.first(),
            variance = variance,
            standardDeviation = standardDeviation,
            coefficientOfVariation = coefficientOfVariation(mean, standardDeviation),
            q1 = q1,
            q2 = q2,
            q3 = q3,
            iqr = q3 - q1
        )
    }

    private fun median(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0

        val middle = values.size / 2
        return if (values.size % 2 == 0) {
            (values[middle - 1] + values[middle]) / 2
        } else {
            values[middle]
        }
    }

    private fun mode(values: List<Double>): String {
        val frequencies = values.groupingBy { it }.eachCount()
        val maxFrequency = frequencies.maxOfOrNull { it.value } ?: return "amodal"

        if (maxFrequency <= 1) {
            return "amodal"
        }

        return frequencies
            .filterValues { it == maxFrequency }
            .keys
            .sorted()
            .joinToString(", ") { NumberFormatter.decimal(it) }
    }

    private fun coefficientOfVariation(mean: Double, standardDeviation: Double): String {
        if (mean == 0.0) return "indefinido"
        return "%.2f%%".format((standardDeviation / kotlin.math.abs(mean)) * 100)
    }
}

private val DESCRIPTIVE_HEADERS = listOf(
    "Media",
    "Mediana",
    "Moda",
    "Minimo",
    "Maximo",
    "Amplitude",
    "Variancia",
    "Desvio Padrao",
    "Coef. Variacao",
    "Q1",
    "Q2",
    "Q3",
    "IQR"
)
