package com.treno.app

import android.app.Application
import com.treno.app.data.db.TrenoDatabase
import com.treno.app.data.repository.TrenoRepository

class TrenoApplication : Application() {
    val database: TrenoDatabase by lazy { TrenoDatabase.get(this) }
    val repository: TrenoRepository by lazy { TrenoRepository(database.dao()) }
}
