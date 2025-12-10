package com.cloud_site_inspection.api;


import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonConverter<FetchSnagItemList> {
    public JsonConverter() {
    }

    public ArrayList<FetchSnagItemList> toArrayList(String jsonString, Class<FetchSnagItemList> clazz) {
        GsonBuilder builder = new GsonBuilder();
        builder.setDateFormat("dd/MM/yy HH:mm:ss");
        Gson gson = builder.create();
        JsonConverter.ListParameterizedType type = new JsonConverter.ListParameterizedType(clazz);
        ArrayList list = (ArrayList) gson.fromJson(jsonString, type);
        return list;
    }

    public List<FetchSnagItemList> toList(String jsonString, Class<FetchSnagItemList> clazz) {
        ArrayList list = this.toArrayList(jsonString, clazz);
        return list;
    }

    public static class ListParameterizedType implements ParameterizedType {
        private Type type;

        private ListParameterizedType(Type type) {
            this.type = type;
        }

        public Type[] getActualTypeArguments() {
            return new Type[]{this.type};
        }

        public Type getRawType() {
            return ArrayList.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }

        @NonNull
        @Override
        public String getTypeName() {
            return null;
        }
    }
}