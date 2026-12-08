package br.edu.uftpr.racha_conta.model.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "despesas",
    foreignKeys = [
        ForeignKey(
            entity = PessoasRateio::class,
            parentColumns = ["id"],
            childColumns = ["pagadorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["pagadorId"])]
)

data class Despesa(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val valor: Double,
    val compartilhada: Boolean,
    val pagadorId: Int? = null
)
