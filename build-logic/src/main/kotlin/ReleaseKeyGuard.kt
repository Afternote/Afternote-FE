import groovy.json.JsonSlurper
import org.gradle.api.GradleException
import org.gradle.api.Project
import java.util.Properties

/**
 * 소셜 로그인 키를 읽으면서 그 자리에서 release 가드까지 배선한다.
 *
 * 키는 루트 `local.properties`(gitignore) → 환경변수 순으로 읽는다 — 빌드 스크립트에 키
 * 문자열을 직접 박지 않기 위한 경로 제한(저장소 유출 시 도용 위험). 읽기와
 * [requireKeyForReleaseBuild] 를 한 호출로 묶은 이유는 회귀 방지다: 같은 키를 굽는 주입
 * 지점이 앞으로 늘 때 가드 호출 한 줄을 빠뜨리면, 빈 키로 소셜 로그인이 불능인 release
 * 산출물이 조용히 다시 나온다 — 이 가드가 막으려는 바로 그 사고(07-13 배포본).
 */
fun Project.socialLoginKey(keyName: String): String {
    val localPropertiesFile = rootProject.file("local.properties")
    val fromLocalProperties =
        if (localPropertiesFile.exists()) {
            localPropertiesFile.inputStream().use { stream ->
                Properties().apply { load(stream) }.getProperty(keyName)
            }
        } else {
            null
        }
    val value = fromLocalProperties ?: System.getenv(keyName) ?: ""
    requireKeyForReleaseBuild(keyName, value)
    return value
}

/**
 * release variant 빌드 시 [value]가 빈 값이면 명확한 메시지로 빌드를 실패시킨다.
 *
 * `localProperties.getProperty(...) ?: System.getenv(...) ?: ""` 폴백은 키가 없어도 빌드를
 * 통과시켜, 소셜 로그인이 불능인 release 산출물을 조용히 만들어낸다. 검증 태스크를
 * `preReleaseBuild` 앞에 걸어 release variant 를 실제로 빌드하는 경우에만 실패시키고,
 * debug 빌드는 기존처럼 빈 값을 허용한다(로컬 개발 편의).
 *
 * 일반적인 소셜 키 주입 지점은 [socialLoginKey] 를 쓸 것 — 읽기와 가드가 한 호출로 묶여
 * 가드 누락 여지가 없다. 이 함수는 값을 다른 경로로 이미 들고 있는 경우의 저수준 진입점.
 */
fun Project.requireKeyForReleaseBuild(
    keyName: String,
    value: String,
) {
    val taskSuffix =
        keyName.split("_").joinToString("") { word ->
            word.lowercase().replaceFirstChar { it.uppercase() }
        }
    registerReleaseBuildGuard(
        taskName = "check${taskSuffix}ForRelease",
        taskDescription = "release 빌드 전에 $keyName 주입 여부를 검증한다.",
        isMissing = value.isBlank(),
        failureMessage =
            """
            |$keyName 가 비어 있어 release 빌드를 중단합니다.
            |빈 키로 빌드된 release APK 는 소셜 로그인이 동작하지 않습니다.
            |루트 local.properties 또는 CI 환경변수 $keyName 를 설정한 뒤 다시 빌드하세요.
            |발급·설정 방법은 README '신규 팀원 빌드 셋업' 섹션 참고.
            """.trimMargin(),
    )
}

/**
 * release 서명 자격 네 키가 하나도 없을 때 release variant 빌드를 시작 시점에 끊는다.
 *
 * 두지 않아도 AGP 가 `packageRelease` 에서 실패시키기는 한다. 다만 R8·lintVital 을 모두 마친
 * 뒤라 느리고(실측 1분 31초) 무엇을 채워야 하는지도 알리지 않는다.
 *
 * [missingKeys] 가 비어 있으면 통과한다. 일부만 기재된 경우는 debug 빌드에서도 잘못된 상태라
 * 호출부가 configuration 단계에서 끊는다.
 */
fun Project.requireReleaseSigningForReleaseBuild(missingKeys: List<String>) {
    registerReleaseBuildGuard(
        taskName = "checkReleaseSigningForRelease",
        taskDescription = "release 빌드 전에 서명 자격 네 키 주입 여부를 검증한다.",
        isMissing = missingKeys.isNotEmpty(),
        failureMessage =
            """
            |release 서명 자격이 없어 release 빌드를 중단합니다.
            |루트 local.properties 누락 항목: ${missingKeys.joinToString()}
            |네 키는 하나의 단위입니다 — 모두 채우세요. debug 와 달리 release 에는 폴백 keystore 가 없습니다.
            |생성·설정 방법은 README '비개발자 APK 배포' 섹션 참고.
            """.trimMargin(),
    )
}

/** 팀 Firebase 프로젝트. 서버도 이 프로젝트로 푸시를 보내고 Crashlytics 도 여기서 본다. */
private const val FIREBASE_PROJECT_ID = "afternote-android"

/** `.github/scripts/create-ci-config.mjs` 가 만드는 CI 전용 자리표시 프로젝트. */
private const val CI_STUB_FIREBASE_PROJECT_ID = "afternote-ci-stub"

/**
 * release variant 가 다른 Firebase 프로젝트의 `google-services.json` 으로 빌드되면 끊는다.
 *
 * 파일은 gitignore 라 각자 받아 둔 옛 사본이 그대로 남을 수 있고, 그 상태로도 빌드와 기동은
 * 정상이다. Play 1.0.2 가 삭제된 프로젝트의 사본으로 빌드돼 푸시 등록이 실패했다 (#2353).
 */
fun Project.requireFirebaseProjectForReleaseBuild() {
    // providers 로 읽어야 파일을 바꿨을 때 configuration cache 가 옛 판정을 되살리지 않는다.
    val config =
        providers.fileContents(layout.projectDirectory.file("google-services.json")).asText.orNull
    val projectInfo = (config?.let { JsonSlurper().parseText(it) } as? Map<*, *>)?.get("project_info")
    val projectId = (projectInfo as? Map<*, *>)?.get("project_id")
    registerReleaseBuildGuard(
        taskName = "checkFirebaseProjectForRelease",
        taskDescription = "release 빌드 전에 google-services.json 의 Firebase 프로젝트를 검증한다.",
        isMissing = projectId != FIREBASE_PROJECT_ID && projectId != CI_STUB_FIREBASE_PROJECT_ID,
        failureMessage =
            """
            |google-services.json 이 $FIREBASE_PROJECT_ID 프로젝트의 것이 아니어서 release 빌드를 중단합니다.
            |현재 project_id: ${projectId ?: "읽을 수 없음"}
            |다른 프로젝트의 설정으로 빌드하면 푸시를 받을 수 없고 오류 기록도 팀 Crashlytics 에 오지 않습니다.
            |Firebase 콘솔의 $FIREBASE_PROJECT_ID 에서 파일을 다시 받아 app/ 에 두세요.
            """.trimMargin(),
    )
}

/**
 * Play 에 올릴 release 빌드(`AFTERNOTE_STORE_DISTRIBUTED_BUILD=true`)가 `main` 에 없는 커밋이면 끊는다.
 *
 * 배포 워크플로는 `main` 에서만 돌지만 로컬 빌드에는 그 조건이 없어, develop 에서 갈라진 코드로
 * Play용 파일을 만들 수 있었다 (#2360).
 */
fun Project.requireMainCommitForPlayBuild() {
    if (providers.environmentVariable("AFTERNOTE_STORE_DISTRIBUTED_BUILD").orNull != "true") return
    val isMainCommit =
        providers
            .exec {
                workingDir(layout.projectDirectory)
                commandLine("git", "merge-base", "--is-ancestor", "HEAD", "refs/remotes/origin/main")
                isIgnoreExitValue = true
            }.result
            .get()
            .exitValue == 0
    registerReleaseBuildGuard(
        taskName = "checkPlayBuildCommitForRelease",
        taskDescription = "Play용 release 빌드 전에 현재 커밋이 origin/main 에 있는지 검증한다.",
        isMissing = !isMainCommit,
        failureMessage =
            """
            |현재 커밋이 origin/main 에 없어 Play용 release 빌드를 중단합니다.
            |Play 에는 main 에서 만든 파일만 올립니다. 올릴 변경을 main 에 병합하고 git fetch 한 뒤 main 에서 빌드하세요.
            |올리지 않을 시험 빌드라면 AFTERNOTE_STORE_DISTRIBUTED_BUILD 를 빼고 빌드하세요.
            """.trimMargin(),
    )
}

/**
 * `preReleaseBuild` 에 매달아 release variant 를 실제로 빌드할 때만 도는 검증 태스크를 등록한다.
 *
 * 판정과 메시지를 값으로 받는 이유는 configuration cache 다 — 태스크 상태가 직렬화되므로 액션
 * 람다가 [Project] 를 캡처하면 안 된다.
 */
private fun Project.registerReleaseBuildGuard(
    taskName: String,
    taskDescription: String,
    isMissing: Boolean,
    failureMessage: String,
) {
    val guard =
        tasks.register(taskName) {
            group = "verification"
            description = taskDescription
            doFirst {
                if (isMissing) {
                    throw GradleException(failureMessage)
                }
            }
        }
    tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(guard) }
}
