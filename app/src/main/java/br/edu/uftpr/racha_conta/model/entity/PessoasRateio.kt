package br.edu.uftpr.racha_conta.model.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pessoaParaRatear",
    indices = [Index(value = ["nome"], unique = true)]
)

data class PessoasRateio(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String
)
