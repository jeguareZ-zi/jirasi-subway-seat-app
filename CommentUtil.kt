package com.jirashi.app

import com.jirashi.app.model.Comment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object CommentUtil {

    private val gson = Gson()

    fun fromJsonList(json: String): List<Comment> {
        val type = object : TypeToken<List<Comment>>() {}.type
        return gson.fromJson(json, type)
    }

    fun toJsonList(comments: List<Comment>): String {
        return gson.toJson(comments)
    }
}
