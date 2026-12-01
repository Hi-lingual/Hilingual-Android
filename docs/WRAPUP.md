# 2026 연말결산 구현

## 모듈과 진입점

- `presentation:wrapup`: P1~P7 Compose UI, 페이지 이동, HTML 기준 모션, 타임캡슐 편집 상태, 저장·공유.
- `data:wrapup`: 조회·봉인 Repository 계약과 목 구현. API 교체 위치에 TODO를 남겼다.
- 홈 배너는 `presentation:home`에 있으며 `presentation:main`이 연말결산 이동을 연결한다. home은 wrapup 모듈을 참조하지 않는다.
- 공통 다운로드 아이콘·로고·텍스트 필드·확인 다이얼로그·ImageExporter를 재사용한다. GUI Image 섹션의 이미지는 3× PNG로 포함하며 P4/P5 일기 사진은 모델의 이미지 URL을 표시한다.
- P2~P5 하단 왼쪽 버튼은 이미지 저장, 오른쪽 버튼은 공유다. 출력은 360×640dp를 현재 화면 밀도로 렌더링하며 모션을 완성 상태로 고정한다.

## Firebase Remote Config

| 키 | 타입 | 기본값 | 역할 |
| --- | --- | --- | --- |
| `wrapup_enabled` | Boolean | `false` | 홈 배너와 연말결산 화면 접근. 열린 화면도 false가 수신되면 닫힌다. |
| `wrapup_icon_enabled` | Boolean | `false` | 계절 앱 런처 아이콘 사용. false는 기존 아이콘으로 복귀한다. |
| `wrapup_survey_url` | String | 빈 문자열 | P7 설문 URL. 유효한 HTTPS 주소가 없으면 설문 버튼을 비활성화한다. |

캐시 값을 먼저 사용하고 fetch/activate 및 실시간 업데이트를 관찰한다. 네트워크 실패 시 캐시를 유지한다. 기존 버전 확인과 fetch가 겹치지 않도록 같은 Mutex로 직렬화한다.

아이콘은 MainActivity를 유지하고 DefaultLauncher/WrapUpLauncher alias를 전환한다. API 33 이상은 일괄 변경하고 이전 버전은 새 alias 활성화 후 이전 alias를 비활성화한다. 리소스와 alias가 포함된 앱을 한 번 배포한 뒤부터 위 키로 제어할 수 있다. Firebase 콘솔 값은 이 작업에서 변경하지 않았다.

## API 연결 전 상태

조회 응답과 봉인은 목 데이터다. 봉인 여부는 프로세스 내 메모리에서만 유지되므로 앱 프로세스 종료 후 초기화된다. 실제 출시 전 조회·봉인 API와 서버의 1회 저장 보장을 연결해야 한다. 서버 응답에 사용자 데이터, 일기 이미지 URL, 봉인 여부, 분석용 flow를 연결한다. 목 flow는 A이며 클라이언트에서 임의의 기준으로 flow를 계산하지 않는다.

입력 초안은 SavedStateHandle로 유지한다. 300자 초과 입력, 공백 봉인, 저장 중 중복 요청과 편집을 막는다. 실패 시 입력을 유지하고 다시 봉인할 수 있다.

## 검증

- `:app:assembleDebug`, `:app:compileReleaseKotlin`, `:app:processReleaseMainManifest` 통과.
- app, core/common, core/designsystem, data/config, data/wrapup, presentation/home, presentation/main, presentation/wrapup의 `ktlintCheck` 통과.
- `:presentation:wrapup:testDebugUnitTest` 6개 통과: 유형·시간 경계, 300자·공백, 중복 봉인, 실패 재시도, 기록 없는 사용자 페이지 구성.
- Android 17 에뮬레이터에서 페이지 UI, 타임캡슐 입력, 네이티브 공유 시트와 미리보기, 갤러리 PNG 1080×1920 저장 확인.
- 디버그 앱 UID에서 launcher alias를 계절 → 기본으로 전환하고 각 런처 resolve 결과 확인.
- 기존 Espresso가 Android 17의 InputManager API와 호환되지 않아 자동 UI 테스트는 SDK 36 이하에서 실행하도록 제한했다. 현재 에뮬레이터에서 자동 UI 테스트 통과를 의미하지 않는다.
- Firebase 콘솔의 실제 원격 토글 전달과 API 통합은 별도 환경 검증이 필요하다.

디버그 전용 `WrapUpPreviewActivity`에서 인증·API 없이 화면을 확인할 수 있다. release에는 포함되지 않는다. `page`는 COVER, LEVEL, NUMBERS, TIME, DIARY, TIME_CAPSULE, ENDING이며 `entries=0`으로 무기록 분기, `motion=true`로 모션을 확인한다.
