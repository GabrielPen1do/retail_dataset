package org.dataset

object SalesDataLoader {
    fun loadFromResource(resourcePath: String): List<Sales> {
        val inputStream = requireNotNull(object {}.javaClass.getResourceAsStream(resourcePath)) {
            "Arquivo nao encontrado: $resourcePath"
        }

        return inputStream.bufferedReader().use { reader ->
            reader.lineSequence()
                .drop(1)
                .filter { it.isNotBlank() }
                .mapNotNull(::parseSale)
                .toList()
        }
    }

    private fun parseSale(rawLine: String): Sales? {
        val columns = rawLine
            .removePrefix("\"")
            .removeSuffix("\"")
            .split(";")

        if (columns.size < SALES_COLUMN_COUNT) {
            return null
        }

        return runCatching {
            Sales(
                invoiceNo = columns[0],
                stockCode = columns[1],
                description = columns[2],
                productCategory = columns[3],
                quantity = columns[4].toInt(),
                unitPrice = columns[5].toDouble(),
                customerID = columns[6],
                country = columns[7],
                continent = columns[8],
                month = columns[9],
                day = columns[10],
                year = columns[11]
            )
        }.getOrNull()
    }

    private const val SALES_COLUMN_COUNT = 12
}
