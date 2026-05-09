package com.example.a71lostandfoundapp;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    @Test
    public void roomDatabaseStoresAndRemovesAdverts() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        AdvertDatabase database = Room.inMemoryDatabaseBuilder(appContext, AdvertDatabase.class)
                .allowMainThreadQueries()
                .build();

        try {
            AdvertDao advertDao = database.advertDao();
            long id = advertDao.insert(new Advert(
                    0L,
                    Advert.TYPE_LOST,
                    "Wallet",
                    "555-1000",
                    "Brown wallet with cards",
                    "10 Apr 2026, 02:30 PM",
                    "Main hall",
                    "Wallets",
                    "content://example/image/1"
            ));

            assertEquals(1, advertDao.getAllAdvertsReversed().size());
            assertEquals(id, advertDao.getAdvert(id).getId());
            assertEquals("Wallet", advertDao.getAdvert(id).getName());
            assertEquals("Wallets", advertDao.getAdvert(id).getCategory());

            advertDao.deleteAdvertById(id);
            assertTrue(advertDao.getAllAdvertsReversed().isEmpty());
        } finally {
            database.close();
        }
    }
}

