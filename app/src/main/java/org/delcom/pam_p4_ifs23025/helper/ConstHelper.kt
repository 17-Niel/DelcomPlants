package org.delcom.pam_p4_ifs23025.helper

class ConstHelper {
    // Route Names
    enum class RouteNames(val path: String) {
        Home(path = "home"),
        Profile(path = "profile"),
        Plants(path = "plants"),
        PlantsAdd(path = "plants/add"),

        PlantsDetail(path = "plants/{plantId}"),
        PlantsEdit(path = "plants/{plantId}/edit"),

        Sports(path = "sports"),
        SportsAdd(path = "sports/add"),

        SportsDetail(path = "sports/{sportId}"),
        SportsEdit(path = "sports/{sportId}/edit"),

    }
}