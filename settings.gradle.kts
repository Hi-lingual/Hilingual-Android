pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Hi-lingual"
// app
include(":app")

// core
include(":core:common")
include(":core:ads")
include(":core:crypto")
include(":core:designsystem")
include(":core:localstorage")
include(":core:navigation")
include(":core:network")
include(":core:ui")
include(":core:notification")
include(":core:work")

// data
include(":data:auth")
include(":data:calendar")
include(":data:diary")
include(":data:user")
include(":data:voca")
include(":data:feed")
include(":data:presigned")
include(":data:config")
include(":data:onboarding")
include(":data:notification")
include(":data:widget")
include(":data:wrapup")

//presentation
include(":presentation:auth")
include(":presentation:diaryfeedback")
include(":presentation:diarywrite")
include(":presentation:home")
include(":presentation:voca")
include(":presentation:main")
include(":presentation:splash")
include(":presentation:mypage")
include(":presentation:feed")
include(":presentation:feedprofile")
include(":presentation:notification")
include(":presentation:feeddiary")
include(":presentation:signup")
include(":presentation:onboarding")
include(":presentation:widget")
include(":presentation:wrapup")

// Benchmarks
include(":baselineprofile")
