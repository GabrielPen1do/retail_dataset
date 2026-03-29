package org.dataset

data class Sales(
    val invoiceNo : String,
    val stockCode : String,
    val description : String,
    val productCategory : String,
    val quantity : Int,
    val unitPrice : Double,
    val customerID : String,
    val country : String,
    val continent : String,
    val month : String,
    val day : String,
    val year : String
){
    val totalSale: Double
        get() = quantity * unitPrice
}
