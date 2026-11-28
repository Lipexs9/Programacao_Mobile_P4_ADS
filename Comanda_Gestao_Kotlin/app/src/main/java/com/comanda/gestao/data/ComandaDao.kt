package com.comanda.gestao.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ComandaDao {

    // ---- Criação (usado pelo módulo de lançamento e pelos dados de exemplo) ----

    @Insert
    suspend fun inserirComanda(comanda: ComandaEntity): Long

    @Insert
    suspend fun inserirItem(item: ItemComandaEntity): Long

    // ---- Visualização ----

    @Transaction
    @Query("SELECT * FROM comandas WHERE aberta = 1 ORDER BY mesa ASC, numero ASC")
    fun observarAbertas(): Flow<List<ComandaComItens>>

    /** Devolve a comanda mesmo se já estiver fechada (a tela de detalhe precisa saber disso). */
    @Transaction
    @Query("SELECT * FROM comandas WHERE numero = :numero")
    fun observarComanda(numero: Long): Flow<ComandaComItens?>

    // ---- Busca: o número digitado vale como mesa OU como número da comanda ----

    @Transaction
    @Query(
        "SELECT * FROM comandas WHERE aberta = 1 AND (mesa = :numero OR numero = :numero) " +
            "ORDER BY mesa ASC, numero ASC",
    )
    fun buscarAbertasPorMesaOuNumero(numero: Long): Flow<List<ComandaComItens>>

    // ---- Edição (só mexe em comandas abertas; devolve quantas linhas foram afetadas) ----

    @Query(
        "UPDATE itens_comanda SET quantidade = :quantidade WHERE id = :itemId " +
            "AND comandaNumero IN (SELECT numero FROM comandas WHERE aberta = 1)",
    )
    suspend fun atualizarQuantidade(itemId: Long, quantidade: Int): Int

    @Query(
        "DELETE FROM itens_comanda WHERE id = :itemId " +
            "AND comandaNumero IN (SELECT numero FROM comandas WHERE aberta = 1)",
    )
    suspend fun removerItem(itemId: Long): Int

    @Query("UPDATE comandas SET aberta = 0 WHERE numero = :numero AND aberta = 1")
    suspend fun fecharComanda(numero: Long): Int
}
