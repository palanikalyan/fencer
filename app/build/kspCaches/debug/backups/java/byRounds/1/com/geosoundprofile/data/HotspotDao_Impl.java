package com.geosoundprofile.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class HotspotDao_Impl implements HotspotDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Hotspot> __insertionAdapterOfHotspot;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<Hotspot> __deletionAdapterOfHotspot;

  private final EntityDeletionOrUpdateAdapter<Hotspot> __updateAdapterOfHotspot;

  private final SharedSQLiteStatement __preparedStmtOfDeleteHotspotById;

  private final SharedSQLiteStatement __preparedStmtOfSetHotspotEnabled;

  public HotspotDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfHotspot = new EntityInsertionAdapter<Hotspot>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `hotspots` (`id`,`name`,`latitude`,`longitude`,`radiusMeters`,`enterSoundMode`,`exitSoundMode`,`isEnabled`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Hotspot entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindDouble(3, entity.getLatitude());
        statement.bindDouble(4, entity.getLongitude());
        statement.bindDouble(5, entity.getRadiusMeters());
        final String _tmp = __converters.fromSoundMode(entity.getEnterSoundMode());
        statement.bindString(6, _tmp);
        final String _tmp_1 = __converters.fromSoundMode(entity.getExitSoundMode());
        statement.bindString(7, _tmp_1);
        final int _tmp_2 = entity.isEnabled() ? 1 : 0;
        statement.bindLong(8, _tmp_2);
        statement.bindLong(9, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfHotspot = new EntityDeletionOrUpdateAdapter<Hotspot>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `hotspots` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Hotspot entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfHotspot = new EntityDeletionOrUpdateAdapter<Hotspot>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `hotspots` SET `id` = ?,`name` = ?,`latitude` = ?,`longitude` = ?,`radiusMeters` = ?,`enterSoundMode` = ?,`exitSoundMode` = ?,`isEnabled` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Hotspot entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindDouble(3, entity.getLatitude());
        statement.bindDouble(4, entity.getLongitude());
        statement.bindDouble(5, entity.getRadiusMeters());
        final String _tmp = __converters.fromSoundMode(entity.getEnterSoundMode());
        statement.bindString(6, _tmp);
        final String _tmp_1 = __converters.fromSoundMode(entity.getExitSoundMode());
        statement.bindString(7, _tmp_1);
        final int _tmp_2 = entity.isEnabled() ? 1 : 0;
        statement.bindLong(8, _tmp_2);
        statement.bindLong(9, entity.getCreatedAt());
        statement.bindLong(10, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteHotspotById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM hotspots WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetHotspotEnabled = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE hotspots SET isEnabled = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertHotspot(final Hotspot hotspot, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfHotspot.insertAndReturnId(hotspot);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteHotspot(final Hotspot hotspot, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfHotspot.handle(hotspot);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateHotspot(final Hotspot hotspot, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfHotspot.handle(hotspot);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteHotspotById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteHotspotById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteHotspotById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setHotspotEnabled(final long id, final boolean isEnabled,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetHotspotEnabled.acquire();
        int _argIndex = 1;
        final int _tmp = isEnabled ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetHotspotEnabled.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Hotspot>> getAllHotspots() {
    final String _sql = "SELECT * FROM hotspots ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"hotspots"}, new Callable<List<Hotspot>>() {
      @Override
      @NonNull
      public List<Hotspot> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfRadiusMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "radiusMeters");
          final int _cursorIndexOfEnterSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "enterSoundMode");
          final int _cursorIndexOfExitSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "exitSoundMode");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Hotspot> _result = new ArrayList<Hotspot>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Hotspot _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpRadiusMeters;
            _tmpRadiusMeters = _cursor.getFloat(_cursorIndexOfRadiusMeters);
            final SoundMode _tmpEnterSoundMode;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfEnterSoundMode);
            _tmpEnterSoundMode = __converters.toSoundMode(_tmp);
            final SoundMode _tmpExitSoundMode;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfExitSoundMode);
            _tmpExitSoundMode = __converters.toSoundMode(_tmp_1);
            final boolean _tmpIsEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Hotspot(_tmpId,_tmpName,_tmpLatitude,_tmpLongitude,_tmpRadiusMeters,_tmpEnterSoundMode,_tmpExitSoundMode,_tmpIsEnabled,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Hotspot>> getAllHotspotsLiveData() {
    final String _sql = "SELECT * FROM hotspots ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"hotspots"}, false, new Callable<List<Hotspot>>() {
      @Override
      @Nullable
      public List<Hotspot> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfRadiusMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "radiusMeters");
          final int _cursorIndexOfEnterSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "enterSoundMode");
          final int _cursorIndexOfExitSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "exitSoundMode");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Hotspot> _result = new ArrayList<Hotspot>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Hotspot _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpRadiusMeters;
            _tmpRadiusMeters = _cursor.getFloat(_cursorIndexOfRadiusMeters);
            final SoundMode _tmpEnterSoundMode;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfEnterSoundMode);
            _tmpEnterSoundMode = __converters.toSoundMode(_tmp);
            final SoundMode _tmpExitSoundMode;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfExitSoundMode);
            _tmpExitSoundMode = __converters.toSoundMode(_tmp_1);
            final boolean _tmpIsEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Hotspot(_tmpId,_tmpName,_tmpLatitude,_tmpLongitude,_tmpRadiusMeters,_tmpEnterSoundMode,_tmpExitSoundMode,_tmpIsEnabled,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getEnabledHotspots(final Continuation<? super List<Hotspot>> $completion) {
    final String _sql = "SELECT * FROM hotspots WHERE isEnabled = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Hotspot>>() {
      @Override
      @NonNull
      public List<Hotspot> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfRadiusMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "radiusMeters");
          final int _cursorIndexOfEnterSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "enterSoundMode");
          final int _cursorIndexOfExitSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "exitSoundMode");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Hotspot> _result = new ArrayList<Hotspot>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Hotspot _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpRadiusMeters;
            _tmpRadiusMeters = _cursor.getFloat(_cursorIndexOfRadiusMeters);
            final SoundMode _tmpEnterSoundMode;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfEnterSoundMode);
            _tmpEnterSoundMode = __converters.toSoundMode(_tmp);
            final SoundMode _tmpExitSoundMode;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfExitSoundMode);
            _tmpExitSoundMode = __converters.toSoundMode(_tmp_1);
            final boolean _tmpIsEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Hotspot(_tmpId,_tmpName,_tmpLatitude,_tmpLongitude,_tmpRadiusMeters,_tmpEnterSoundMode,_tmpExitSoundMode,_tmpIsEnabled,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Hotspot>> getEnabledHotspotsFlow() {
    final String _sql = "SELECT * FROM hotspots WHERE isEnabled = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"hotspots"}, new Callable<List<Hotspot>>() {
      @Override
      @NonNull
      public List<Hotspot> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfRadiusMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "radiusMeters");
          final int _cursorIndexOfEnterSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "enterSoundMode");
          final int _cursorIndexOfExitSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "exitSoundMode");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Hotspot> _result = new ArrayList<Hotspot>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Hotspot _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpRadiusMeters;
            _tmpRadiusMeters = _cursor.getFloat(_cursorIndexOfRadiusMeters);
            final SoundMode _tmpEnterSoundMode;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfEnterSoundMode);
            _tmpEnterSoundMode = __converters.toSoundMode(_tmp);
            final SoundMode _tmpExitSoundMode;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfExitSoundMode);
            _tmpExitSoundMode = __converters.toSoundMode(_tmp_1);
            final boolean _tmpIsEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Hotspot(_tmpId,_tmpName,_tmpLatitude,_tmpLongitude,_tmpRadiusMeters,_tmpEnterSoundMode,_tmpExitSoundMode,_tmpIsEnabled,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getHotspotById(final long id, final Continuation<? super Hotspot> $completion) {
    final String _sql = "SELECT * FROM hotspots WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Hotspot>() {
      @Override
      @Nullable
      public Hotspot call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfRadiusMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "radiusMeters");
          final int _cursorIndexOfEnterSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "enterSoundMode");
          final int _cursorIndexOfExitSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "exitSoundMode");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Hotspot _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpRadiusMeters;
            _tmpRadiusMeters = _cursor.getFloat(_cursorIndexOfRadiusMeters);
            final SoundMode _tmpEnterSoundMode;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfEnterSoundMode);
            _tmpEnterSoundMode = __converters.toSoundMode(_tmp);
            final SoundMode _tmpExitSoundMode;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfExitSoundMode);
            _tmpExitSoundMode = __converters.toSoundMode(_tmp_1);
            final boolean _tmpIsEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Hotspot(_tmpId,_tmpName,_tmpLatitude,_tmpLongitude,_tmpRadiusMeters,_tmpEnterSoundMode,_tmpExitSoundMode,_tmpIsEnabled,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public LiveData<Hotspot> getHotspotByIdLiveData(final long id) {
    final String _sql = "SELECT * FROM hotspots WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return __db.getInvalidationTracker().createLiveData(new String[] {"hotspots"}, false, new Callable<Hotspot>() {
      @Override
      @Nullable
      public Hotspot call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfRadiusMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "radiusMeters");
          final int _cursorIndexOfEnterSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "enterSoundMode");
          final int _cursorIndexOfExitSoundMode = CursorUtil.getColumnIndexOrThrow(_cursor, "exitSoundMode");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Hotspot _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final double _tmpLatitude;
            _tmpLatitude = _cursor.getDouble(_cursorIndexOfLatitude);
            final double _tmpLongitude;
            _tmpLongitude = _cursor.getDouble(_cursorIndexOfLongitude);
            final float _tmpRadiusMeters;
            _tmpRadiusMeters = _cursor.getFloat(_cursorIndexOfRadiusMeters);
            final SoundMode _tmpEnterSoundMode;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfEnterSoundMode);
            _tmpEnterSoundMode = __converters.toSoundMode(_tmp);
            final SoundMode _tmpExitSoundMode;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfExitSoundMode);
            _tmpExitSoundMode = __converters.toSoundMode(_tmp_1);
            final boolean _tmpIsEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Hotspot(_tmpId,_tmpName,_tmpLatitude,_tmpLongitude,_tmpRadiusMeters,_tmpEnterSoundMode,_tmpExitSoundMode,_tmpIsEnabled,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getHotspotCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM hotspots";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getEnabledHotspotCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM hotspots WHERE isEnabled = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
