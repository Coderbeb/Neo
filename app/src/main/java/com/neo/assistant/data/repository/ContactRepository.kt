package com.neo.assistant.data.repository

import com.neo.assistant.data.dao.ContactAliasDao
import com.neo.assistant.data.entities.ContactAlias
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepository @Inject constructor(
    private val contactAliasDao: ContactAliasDao
) {
    private val aliasMap = HashMap<String, ContactAlias>()

    suspend fun loadAll() {
        val aliases = contactAliasDao.getAll()
        aliasMap.clear()
        for (alias in aliases) {
            aliasMap[alias.aliasName.lowercase()] = alias
        }
    }

    fun lookupAlias(name: String): ContactAlias? {
        return aliasMap[name.lowercase()]
    }

    suspend fun addAlias(aliasName: String, actualName: String, phoneNumber: String) {
        val alias = ContactAlias(aliasName = aliasName, actualName = actualName, phoneNumber = phoneNumber)
        contactAliasDao.insert(alias)
        aliasMap[aliasName.lowercase()] = alias
    }

    suspend fun removeAlias(alias: ContactAlias) {
        contactAliasDao.delete(alias)
        aliasMap.remove(alias.aliasName.lowercase())
    }

    fun getAllAliases(): List<ContactAlias> = aliasMap.values.toList()
}
