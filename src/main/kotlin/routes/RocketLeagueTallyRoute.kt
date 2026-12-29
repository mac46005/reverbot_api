package com.example.routes

import com.example.responses.rocketleague.CreateGameResultRequest
import com.example.responses.rocketleague.UpdateGameResultRequest
import com.example.responses.rocketleague.toDto
import com.example.responses.rocketleague.toDtoList
import com.example.services.RocketLeagueTallyManagementService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.rocketLeagueTallyRoute(
    rocketLeagueTallyManagementService: RocketLeagueTallyManagementService
) {
    route("/rocket-league-tally") {
        post {
            val req = call.receive<CreateGameResultRequest>()

            val id = rocketLeagueTallyManagementService.createGameResult(
                req.mode,
                req.isWin,
                req.mvp
            )

            return@post call.respond(HttpStatusCode.Created, id)
        }
        get("unranked-counts") {
            val gameCounts = rocketLeagueTallyManagementService.getUnrankedGameCounts()
            return@get call.respond(HttpStatusCode.OK, gameCounts.toDto())
        }

        get("/todays-unranked-counts") {
            val games = rocketLeagueTallyManagementService.getUnrankedGameCountsForToday()
            return@get call.respond(games.toDto())
        }

        get("/todays-unranked-games") {
            val counts = rocketLeagueTallyManagementService.getUnrankedGameResultsFromToday()

            return@get call.respond(counts.toDtoList())
        }

        get("/todays-unranked-ratios") {
            val ratios = rocketLeagueTallyManagementService.getUnrankedMvpRationsForToday()
            return@get call.respond(ratios.toDtoList())
        }


        get("/past-month-games") {
            val games = rocketLeagueTallyManagementService.getUnrankedGameResultsForPastMonth()
            return@get call.respond(games.toDtoList())
        }

        get("/past-month-game-counts") {
            val counts = rocketLeagueTallyManagementService.getUnrankedGameCountsForPastMonth()
            return@get call.respond(counts.toDto())
        }

        put("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull() ?: return@put call.respond(HttpStatusCode.BadRequest)
            val req = call.receive<UpdateGameResultRequest>()

            val isUpdated = rocketLeagueTallyManagementService.updateGameResult(
                id,
                req.mode,
                req.isWin
            )

            if (isUpdated) {
                return@put call.respond(HttpStatusCode.OK)
            } else {
                return@put call.respond(HttpStatusCode.NotFound)
            }
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull() ?: return@delete call.respond(HttpStatusCode.BadRequest)
            val isDeleted = rocketLeagueTallyManagementService.deleteGameResult(id)
            return@delete call.respond(isDeleted)
        }
    }
}