package com.example.gvnrcup.api

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// ----------------- LOGIN -----------------
data class LoginRequest(
    val username: String,
    val password: String,
    val role: String
)

data class LoginResponse(
    val status: String,
    val message: String,
    val data: UserData?
)

data class UserData(
    val id: Int,
    val username: String,
    val role: String
)

// ----------------- ADMIN REQUESTS -----------------
data class RegisterPlayerRequest(
    val name: String,
    val id_no: String,
    val yob: String,
    val position: String,
    val team_id: Int,
    val photo: String? = null
)

// Request
data class RegisterTeamRequest(
    val name: String,
    val ward: String,
    val constituency: String? = null,
    val county: String? = null
)
// Response
data class RegisterTeamResponse(
    val status: String,
    val message: String,
    val data: TeamIdData? = null
)
data class TeamIdData(
    val team_id: Int
)

// --- DropdownItem (for counties/constituencies/wards) ---

interface DropdownItemBase {
    val id: String
    val name: String
}
data class DropdownItem(
    val id: Int,
    val name: String,
    val county_id: Int? = null,
    val constituency_id: Int? = null
)
//
//data class Pool(
//    override val id: String,
//    override val name: String
//) : DropdownItemBase

data class DropdownData(
    val wards: List<DropdownItem>,
    val constituencies: List<DropdownItem>,
    val counties: List<DropdownItem>
)


data class TransferPlayerRequest(
    val player_id: String,
    val new_team_id: String
)

data class UpdateScoresRequest(
    val match_id: String,
    val score_home: String,
    val score_away: String
)

// ---- Data models (matching your get_players.php output) ----
// --- Team ---
data class Team(
    val id: Int,
    val name: String,
    val county_id: Int?,
    val constituency_id: Int?,
    val ward_id: Int?
)

// --- Team Details ---
data class TeamDetail(
    val id: Int,
    val name: String,
    val ward: String,
    val constituency: String?,
    val county: String?,
    val created_at: String?,
    val officials: List<TeamOfficial> = emptyList()
)

// --- Team Official ---
data class TeamOfficial(
    val id: Int,
    val team_id: Int,
    val name: String,
    val position: String,
    val id_no: String,
    val phone: String,
    val created_at: String?
)

// --- Requests ---
// Single request model with action
data class ManageOfficialRequest(
    val action: String,  // "add", "update", "delete"
    val id: Int? = null,
    val team_id: Int? = null,
    val name: String? = null,
    val position: String? = null,
    val id_no: String? = null,
    val phone: String? = null
)

data class Player(
    val id: Int,
    val id_no: String?,
    val name: String,
    val year_of_birth: String?,
    val team_id: Int,
    val position: String,
    val photo: String? = null,
    val created_at: String? = null
)



data class IdRequest(val id: String)

data class Standing(
    val team_id: String,
    val team_name: String,
    val points: Int,
    val played: Int,
    val won: Int,
    val lost: Int,
    val drawn: Int
)
//
data class Pool(
    val id: String,
    val name: String

)

data class FixtureResponse(
    val status: String,
    val message: String?,
    val data: List<FixturePool>?
)

data class RegionItem(val id: Int, val name: String)
data class Fixture(val id: Int, val match_date: String?, val team1: String, val team2: String, val status: String)

data class FixturePool(
    val pool_id: Int,
    val pool_name: String,
    val fixtures: List<Fixture>
)


// ----------------- GENERIC RESPONSE -----------------
data class ApiResponse<T>(
    val status: String,
    val message: String,
    val data: T? = null
)

// ----------------- API SERVICE -----------------
interface ApiService {

    // ----------------- LOGIN -----------------
    @POST("login.php")
    @Headers("Content-Type: application/json")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // ----------------- PLAYER / TEAM CRUD -----------------
    @POST("register_player.php")
    fun registerPlayer(@Body request: RegisterPlayerRequest): Call<ApiResponse<Any>>

    @POST("register_team.php")
    suspend fun registerTeam(@Body request: RegisterTeamRequest): RegisterTeamResponse

    @POST("transfer_player.php")
    fun transferPlayer(@Body request: TransferPlayerRequest): Call<ApiResponse<Unit>>

    // ----------------- SCORES -----------------
    @POST("update_scores.php")
    fun updateScores(@Body request: UpdateScoresRequest): Call<ApiResponse<Unit>>

    // ----------------- FETCH DATA -----------------
    // Keep older POST endpoints if you use them elsewhere
    @POST("get_fixture.php")
    fun getFixture(@Body request: Map<String, String>): Call<ApiResponse<List<Fixture>>>

    @POST("get_standings.php")
    fun getStandings(@Body request: Map<String, String>): Call<ApiResponse<List<Standing>>>

    @POST("generate_pools.php")
    fun generatePools(@Body request: Map<String, String>): Call<ApiResponse<List<Pool>>>

    // ---- TEAMS: use GET so you can call getTeams("all") easily ----
    @GET("get_teams.php")
    suspend fun getTeams(@Query("id") id: String = "all"): ApiResponse<List<Team>>


    // ---- POOLS ----
    @POST("get_pools.php")
    fun getPools(@Body request: Map<String, String>): Call<ApiResponse<List<Pool>>>

    // ---- Single player (GET) - assumes get_player.php accepts ?id=... ----
    @GET("get_player.php")
    fun getPlayer(@Query("id") id: Int): Call<ApiResponse<Player>>

    // Team details
    @GET("get_team_details.php")
    suspend fun getTeamDetails(@Query("team_id") teamId: Int): ApiResponse<Map<String, Any>>

    @POST("update_team.php")
    suspend fun updateTeam(@Body request: Map<String, String>): ApiResponse<Unit>

    @POST("manage_official.php")
    suspend fun manageOfficial(@Body request: Map<String, String>): ApiResponse<Unit>

    // ---- OFFICIALS ----
    @POST("manage_official.php")
    suspend fun manageOfficial(@Body request: ManageOfficialRequest): ApiResponse<Unit>

    @GET("get_team_officials.php")
    suspend fun getTeamOfficials(@Query("team_id") teamId: Int): ApiResponse<List<TeamOfficial>>

    @GET("get_dropdowns.php")
    suspend fun getDropdownData(): ApiResponse<DropdownData>

    @FormUrlEncoded
    @POST("get_fixtures.php")
    fun getFixtures(
        @Field("id") id: String = "all",
        @Field("region_type") regionType: String? = null,
        @Field("region_id") regionId: String? = null
    ): Call<ApiResponse<List<Fixture>>>

    @GET("get_regions.php")
    suspend fun getRegions(@Query("region_type") regionType: String): ApiResponse<List<RegionItem>>

    @FormUrlEncoded
    @POST("get_fixtures_by_region.php")
    suspend fun getFixturesByRegion(
        @FieldMap params: Map<String, String>
    ): ApiResponse<List<FixturePool>>



    // ---- Players by team (GET) matching your get_players.php?team_id=... ----
    @GET("get_players.php")
    suspend fun getPlayersByTeam(
        @Query("team_id") teamId: Int,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): ApiResponse<List<Player>>


    // ----------------- FACTORY -----------------
    companion object {
        fun create(): ApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl("https://www.aaagrowers.co.ke/govcup/api/") // change if needed
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            return retrofit.create(ApiService::class.java)
        }
    }
}
