package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContactEntity::class,
        ChatEntity::class,
        MessageEntity::class,
        StatusEntity::class,
        CallLogEntity::class,
        ChannelEntity::class,
        CommunityEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AfnanDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun statusDao(): StatusDao
    abstract fun callLogDao(): CallLogDao
    abstract fun channelDao(): ChannelDao
    abstract fun communityDao(): CommunityDao

    companion object {
        @Volatile
        private var INSTANCE: AfnanDatabase? = null

        fun getInstance(context: Context): AfnanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AfnanDatabase::class.java,
                    "afnan_chat.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
