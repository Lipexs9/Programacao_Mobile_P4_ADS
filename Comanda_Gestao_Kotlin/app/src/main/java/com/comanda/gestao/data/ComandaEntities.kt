package com.comanda.gestao.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import kotlin.math.abs

// Modelo de dados espelhando o app Flutter (Comanda / ItemComanda).
// Preços sempre em centavos: R$ 12,50 = 1250.

@Entity(tableName = "comandas")
data class ComandaEntity(
    @PrimaryKey(autoGenerate = true) val numero: Long = 0,
    val mesa: Int,
    val aberta: Boolean = true, // false = pedido finalizado
    val observacao: String = "",
)

@Entity(
    tableName = "itens_comanda",
    foreignKeys = [
        ForeignKey(
            entity = ComandaEntity::class,
            parentColumns = ["numero"],
            childColumns = ["comandaNumero"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["comandaNumero"])],
)
data class ItemComandaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val comandaNumero: Long,
    val nomeProduto: String,
    val preco: Int,
    val quantidade: Int = 1,
) {
    val total: Int get() = preco * quantidade
}

/** Uma comanda já com os seus itens (o que as telas realmente usam). */
data class ComandaComItens(
    @Embedded val comanda: ComandaEntity,
    @Relation(parentColumn = "numero", entityColumn = "comandaNumero")
    val itens: List<ItemComandaEntity>,
) {
    val total: Int get() = itens.sumOf { it.total }
    val totalDeUnidades: Int get() = itens.sumOf { it.quantidade }
}

/** 1250 -> "R$ 12,50" (mesmo formato do app Flutter). */
fun formatarReais(centavos: Int): String {
    val sinal = if (centavos < 0) "-" else ""
    val valor = abs(centavos.toLong())
    return "${sinal}R\$ ${valor / 100},${(valor % 100).toString().padStart(2, '0')}"
}
