package com.robin.v2exdemo.data.model.bean

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class BeanJsonTest {

    private val gson = Gson()

    @Test
    fun `hot bean maps json fields`() {
        val json = """
            {
              "id": 123,
              "title": "Hello V2EX",
              "url": "https://www.v2ex.com/t/123",
              "replies": 7,
              "last_modified": 1700000000,
              "last_reply_by": "alice",
              "member": {"username": "bob", "avatar_large": "avatar.png"},
              "node": {"name": "android", "title": "Android"}
            }
        """.trimIndent()

        val bean = gson.fromJson(json, HotBean::class.java)

        assertEquals(123, bean.id)
        assertEquals("Hello V2EX", bean.title)
        assertEquals(7, bean.replies)
        assertEquals("alice", bean.last_reply_by)
        assertEquals("bob", bean.member?.username)
        assertEquals("Android", bean.node?.title)
    }

    @Test
    fun `node info maps json fields`() {
        val json = """
            {
              "id": 1,
              "name": "python",
              "title": "Python",
              "header": "Python 节点",
              "topics": 42,
              "url": "https://www.v2ex.com/go/python"
            }
        """.trimIndent()

        val node = gson.fromJson(json, NodeInfo::class.java)

        assertNotNull(node)
        assertEquals("python", node.name)
        assertEquals("Python", node.title)
        assertEquals(42, node.topics)
    }
}
