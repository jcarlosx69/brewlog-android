package es.juancarlos.brewlog

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import es.juancarlos.brewlog.core.database.AppDatabase
import es.juancarlos.brewlog.feature.coffee.data.local.entity.CoffeeEntity
import es.juancarlos.brewlog.feature.coffee.data.local.toDomain
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoffeeDaoTest {

    @Test
    fun refillKeepsBagSizeAndCostPerCup() = runBlocking<Unit> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.coffeeDao()
            val id = dao.insertCoffee(
                CoffeeEntity(
                    name = "Huila",
                    roaster = "Hola",
                    origin = "Huila",
                    country = "Colombia",
                    process = ProcessType.WASHED,
                    roastDate = 0L,
                    restDaysIdeal = 10,
                    initialWeightGrams = 250.0,
                    remainingWeightGrams = 100.0,
                    bagPriceEur = 12.0
                )
            )

            dao.refillCoffeeBag(id, 250.0)

            val coffee = dao.getCoffeeById(id).first()!!.toDomain()
            assertEquals(350.0, coffee.remainingWeightGrams, 0.01)
            assertEquals(250.0, coffee.initialWeightGrams, 0.01)
            assertEquals(0.864, coffee.costPerCupEur(18.0)!!, 0.001)
        } finally {
            db.close()
        }
    }
}