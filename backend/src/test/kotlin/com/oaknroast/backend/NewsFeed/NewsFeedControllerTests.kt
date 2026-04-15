package com.oaknroast.backend.NewsFeed

import com.oaknroast.backend.TestSecurityConfig
import com.oaknroast.backend.newsFeed.DTO.EditPostDTO
import com.oaknroast.backend.newsFeed.DTO.NewPostDTO
import com.oaknroast.backend.newsFeed.DTO.PostDTO
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.client.exchange
import org.springframework.context.annotation.Import
import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.http.*
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.jdbc.Sql
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import java.time.LocalDate

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestSecurityConfig::class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Sql(
    scripts = [
        "/sql/clean.sql",
        "/sql/insert_users.sql",
        "/sql/insert_news_posts.sql"
    ],
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class NewsFeedControllerTests {

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    private fun authHeaders(token: String): HttpHeaders {
        return HttpHeaders().apply {
            setBearerAuth(token)
        }
    }

    private fun adminEntity(): HttpEntity<Void> = HttpEntity(authHeaders("admin-token"))
    private fun customerEntity(): HttpEntity<Void> = HttpEntity(authHeaders("customer-token"))

    private fun <T> adminEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("admin-token"))
    private fun <T> customerEntity(body: T): HttpEntity<T> = HttpEntity(body, authHeaders("customer-token"))

    private fun <T> createMultipartRequest(partName: String, dto: T, file: Resource? = null): MultiValueMap<String, Any> {
        val body = LinkedMultiValueMap<String, Any>()
        val dtoHeaders = HttpHeaders()
        dtoHeaders.contentType = MediaType.APPLICATION_JSON
        body.add(partName, HttpEntity(dto, dtoHeaders))
        if (file != null) {
            body.add("file", file)
        }
        return body
    }

    private fun <T> adminMultipartEntity(partName: String, dto: T, file: Resource? = null): HttpEntity<MultiValueMap<String, Any>> {
        val body = createMultipartRequest(partName, dto, file)
        val headers = authHeaders("admin-token")
        headers.contentType = MediaType.MULTIPART_FORM_DATA
        return HttpEntity(body, headers)
    }

    private fun <T> customerMultipartEntity(partName: String, dto: T, file: Resource? = null): HttpEntity<MultiValueMap<String, Any>> {
        val body = createMultipartRequest(partName, dto, file)
        val headers = authHeaders("customer-token")
        headers.contentType = MediaType.MULTIPART_FORM_DATA
        return HttpEntity(body, headers)
    }

    @Test
    fun shouldGetAllNewsPosts() {
        val response = restTemplate.exchange<Array<PostDTO>>(
            "/newsFeed/all",
            HttpMethod.GET,
            customerEntity()
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val posts = response.body!!
        assertThat(posts.size).isEqualTo(3)
        assertThat(posts.map { it.title }).containsExactlyInAnyOrder(
            "Welcome to Oak & Roast!",
            "Special Easter Offer",
            "New Menu Item: Halloumi Burger"
        )
    }

    @Test
    fun shouldGetNewsPostById() {
        val response = restTemplate.exchange<PostDTO>(
            "/newsFeed/1",
            HttpMethod.GET,
            customerEntity()
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val post = response.body!!
        assertThat(post.id).isEqualTo(1L)
        assertThat(post.title).isEqualTo("Welcome to Oak & Roast!")
        assertThat(post.content).isEqualTo("We are excited to launch our new news feed. Stay tuned for updates and offers!")
        assertThat(post.mediaURI).isEqualTo("newsFeed/welcome.png")
        assertThat(post.publishDate).isEqualTo(LocalDate.parse("2026-04-01"))
    }

    @Test
    fun shouldCreateNewsPostAsAdmin() {
        val newPost = NewPostDTO(
            title = "New Summer Drinks",
            content = "Cool down with our new refreshing summer drinks!"
        )

        val file = object : ByteArrayResource("fake image content".toByteArray()) {
            override fun getFilename(): String = "summer.png"
        }

        val response = restTemplate.exchange<PostDTO>(
            "/newsFeed",
            HttpMethod.POST,
            adminMultipartEntity("newsPost", newPost, file)
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        val createdPost = response.body!!
        assertThat(createdPost.id).isNotNull()
        assertThat(createdPost.title).isEqualTo(newPost.title)
        assertThat(createdPost.content).isEqualTo(newPost.content)
        assertThat(createdPost.mediaURI).isNotNull()
        assertThat(createdPost.publishDate).isEqualTo(LocalDate.now())
    }

    @Test
    fun shouldCreateNewsPostWithoutFileAsAdmin() {
        val newPost = NewPostDTO(
            title = "Maintenance Notice",
            content = "We will be closed for maintenance on Monday."
        )

        val response = restTemplate.exchange<PostDTO>(
            "/newsFeed",
            HttpMethod.POST,
            adminMultipartEntity("newsPost", newPost)
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        val createdPost = response.body!!
        assertThat(createdPost.mediaURI).isNull()
        assertThat(createdPost.title).isEqualTo(newPost.title)
    }

    @Test
    fun customerShouldNotCreateNewsPost() {
        val newPost = NewPostDTO(title = "Title", content = "Content")
        val response = restTemplate.exchange<String>(
            "/newsFeed",
            HttpMethod.POST,
            customerMultipartEntity("newsPost", newPost)
        )

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
    }

    @Test
    fun shouldUpdateNewsPostAsAdmin() {
        val edits = EditPostDTO(
            title = "Updated Title",
            content = "Updated Content",
            removeUri = false
        )

        val response = restTemplate.exchange<PostDTO>(
            "/newsFeed/1",
            HttpMethod.PUT,
            adminMultipartEntity("edits", edits)
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updatedPost = response.body!!
        assertThat(updatedPost.id).isEqualTo(1L)
        assertThat(updatedPost.title).isEqualTo("Updated Title")
        assertThat(updatedPost.content).isEqualTo("Updated Content")
        assertThat(updatedPost.mediaURI).isEqualTo("newsFeed/welcome.png") // Remained the same
    }

    @Test
    fun shouldUpdateNewsPostWithNewFileAsAdmin() {
        val edits = EditPostDTO(
            title = "Updated Title",
            content = null,
            removeUri = false
        )
        val file = object : ByteArrayResource("new image".toByteArray()) {
            override fun getFilename(): String = "new.png"
        }

        val response = restTemplate.exchange<PostDTO>(
            "/newsFeed/2",
            HttpMethod.PUT,
            adminMultipartEntity("edits", edits, file)
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updatedPost = response.body!!
        assertThat(updatedPost.mediaURI).isNotNull()
        assertThat(updatedPost.mediaURI).isNotEqualTo("newsFeed/welcome.png")
    }

    @Test
    fun shouldRemoveMediaFromNewsPost() {
        val edits = EditPostDTO(
            title = null,
            content = null,
            removeUri = true
        )

        val response = restTemplate.exchange<PostDTO>(
            "/newsFeed/1",
            HttpMethod.PUT,
            adminMultipartEntity("edits", edits)
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        val updatedPost = response.body!!
        assertThat(updatedPost.mediaURI).isNull()
    }

    @Test
    fun shouldDeleteNewsPostAsAdmin() {
        val response = restTemplate.exchange<Void>(
            "/newsFeed/3",
            HttpMethod.DELETE,
            adminEntity()
        )

        assertEquals(HttpStatus.NO_CONTENT, response.statusCode)

        // Verify it's gone
        val getResponse = restTemplate.exchange<Array<PostDTO>>(
            "/newsFeed/all",
            HttpMethod.GET,
            customerEntity()
        )
        assertThat(getResponse.body!!.map { it.id }).doesNotContain(3L)
    }

    @Test
    fun customerShouldNotDeleteNewsPost() {
        val response = restTemplate.exchange<String>(
            "/newsFeed/1",
            HttpMethod.DELETE,
            customerEntity()
        )

        assertEquals(HttpStatus.FORBIDDEN, response.statusCode)
    }
}
