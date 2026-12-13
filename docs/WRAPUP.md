# 2026 연말결산 구현

## 모듈과 진입점

- `presentation:wrapup`: P1~P7 Compose UI, 페이지 이동, HTML 기준 모션, 타임캡슐 편집 상태, 저장·공유.
- `data:wrapup`: 2026 연말결산 조회와 타임캡슐 작성 API, 서버 응답 기반 모델 및 Repository 구현.
- 홈 배너는 `presentation:home`에 있으며 `presentation:main`이 연말결산 이동을 연결한다. home은 wrapup 모듈을 참조하지 않는다.
- 공통 다운로드 아이콘·로고·텍스트 필드·확인 다이얼로그·ImageExporter를 재사용한다. GUI Image 섹션의 이미지는 3× PNG로 포함하며 P4/P5 일기 사진은 모델의 이미지 URL을 표시한다.
- P2~P5 하단 왼쪽 버튼은 이미지 저장, 오른쪽 버튼은 공유다. 출력은 360×640dp를 현재 화면 밀도로 렌더링하며 모션을 완성 상태로 고정한다.

## Firebase Remote Config

| 키 | 타입 | 기본값 | 역할 |
| --- | --- | --- | --- |
| `wrapup_2026_enabled` | Boolean | `false` | 긴급 노출 중단 스위치. false이면 홈 배너와 열린 연말결산 화면을 숨긴다. 계절 런처 아이콘도 이 값을 사용한다. |
| `wrapup_2026_start_at` | String | 빈 문자열 | 연말결산 노출 시작 시각. ISO-8601 UTC·offset 또는 KST 로컬 시각을 지원한다. |
| `wrapup_2026_end_at` | String | 빈 문자열 | 연말결산 노출 종료 시각. 시작·종료 시각을 포함한 기간에만 노출한다. |

홈 배너와 연말결산 화면은 `enabled == true`이면서 현재 시각이 시작·종료 기간 안에 있을 때만 노출한다. 배너 클릭으로 화면에 진입해 `WrapUpViewModel`이 생성된 뒤 조회 API를 호출한다. 캐시 값을 먼저 사용하고 fetch/activate 및 실시간 업데이트를 관찰한다. 네트워크 실패 시 캐시를 유지한다. 기존 버전 확인과 fetch가 겹치지 않도록 같은 Mutex로 직렬화한다.

신규 `wrapup_2026_enabled`가 원격에 게시된 경우 해당 값을 최우선으로 사용한다. 아직 게시되지 않은 환경에서는 마이그레이션 호환을 위해 기존 `wrapup_enabled` 값으로 fallback한다. 신규 키가 명시적으로 `false`이면 기존 키가 `true`여도 노출하지 않는다.

아이콘은 MainActivity를 유지하고 DefaultLauncher/WrapUpLauncher alias를 전환한다. API 33 이상은 일괄 변경하고 이전 버전은 새 alias 활성화 후 이전 alias를 비활성화한다. 리소스와 alias가 포함된 앱을 한 번 배포한 뒤부터 위 키로 제어할 수 있다. Firebase 콘솔 값은 이 작업에서 변경하지 않았다.

## API 연동

조회는 `GET /api/v1/wrap-up/2026`, 타임캡슐 작성은 `POST /api/v1/wrap-up/2026/time-capsule`을 사용하며 작성 body는 `{ "content": String }`이다.

`WrapUpModel`은 서버 응답과 동일하게 `diaryType`, `numbers`, nullable `writingTime`·`firstDiary`·`longestDiary`, `timeCapsule` 구조를 사용한다. 유형과 시간대는 앱에서 다시 계산하지 않고 서버 enum을 그대로 화면 모델로 변환한다. 기록이 없으면 통계·시간·일기 페이지를 건너뛴다. `Fake`, `FakeEmpty`, `FakeSealed`는 Preview와 테스트 전용이다.

GET/POST 실패는 `onLogFailure`에서 기본 스택 트레이스와 함께 `WrapUp` 태그로 요청 경로, 예외 타입·메시지·원인, HTTP 상태와 서버 에러 바디를 기록한다. 사용자 화면은 현재 조회 재시도 화면과 타임캡슐 저장 실패 토스트를 사용하며 오류 코드별 UI 분기는 적용하지 않았다.

입력 초안은 SavedStateHandle로 유지한다. 300자 초과 입력, 공백 봉인, 저장 중 중복 요청과 편집을 막는다. 실패 시 입력을 유지하고 다시 봉인할 수 있다. 성공 후에는 서버 응답에 맞춰 화면의 봉인 상태를 갱신한다.

P7 설문은 Remote Config가 아닌 `https://forms.gle/wxovvJJxKpojVuM89` 고정 링크를 사용한다.

## 검증

- `:app:assembleDebug`, `:app:compileReleaseKotlin`, `:app:processReleaseMainManifest` 통과.
- app, core/common, core/designsystem, data/config, data/wrapup, presentation/home, presentation/main, presentation/wrapup의 `ktlintCheck` 통과.
- `:data:wrapup:testDebugUnitTest`, `:data:config:testDebugUnitTest`, `:presentation:wrapup:testDebugUnitTest` 통과: 서버 DTO 변환, Remote Config 기간 경계, 300자·공백, 중복 봉인, 실패 재시도, 기록 없는 사용자 페이지 구성을 검증한다.
- Android 17 에뮬레이터에서 페이지 UI, 타임캡슐 입력, 네이티브 공유 시트와 미리보기, 갤러리 PNG 1080×1920 저장 확인.
- 디버그 앱 UID에서 launcher alias를 계절 → 기본으로 전환하고 각 런처 resolve 결과 확인.
- 기존 Espresso가 Android 17의 InputManager API와 호환되지 않아 자동 UI 테스트는 SDK 36 이하에서 실행하도록 제한했다. 현재 에뮬레이터에서 자동 UI 테스트 통과를 의미하지 않는다.
- Firebase 콘솔의 실제 원격 설정 전달과 인증된 운영 API 통합은 별도 환경 검증이 필요하다.

디버그 전용 `WrapUpPreviewActivity`에서 인증·API 없이 화면을 확인할 수 있다. release에는 포함되지 않는다. `page`는 COVER, LEVEL, NUMBERS, TIME, DIARY, TIME_CAPSULE, ENDING이며 `entries=0`으로 무기록 분기, `motion=true`로 모션을 확인한다. `sealed=true`로 봉인 완료 상태를 확인한다. Compose Preview에는 P1~P7, 무기록 유형·엔딩, 봉인 완료 화면을 각각 제공하며 모션을 완성 상태로 고정한다.

## HTML 모션 대조 보완

`연말결산/hilingual-2026-html/android`의 8개 HTML을 대조해 다음 효과와 순서를 보완했다. HTML의 탭 재생과 URL 쿼리는 가이드 미리보기 전용이므로 앱의 페이지 이동·버튼 동작으로 옮기지 않는다.

| 화면 | 반영한 모션 |
| --- | --- |
| 공통 | 별의 일부가 서로 다른 주기로 반짝임. 모션 비활성화 시 정지하고 저장·공유에서는 완성 상태를 사용한다. |
| P1 | 단어의 하단 기준 팝·위로 이동, 말풍선 팝과 1.6초 반복 부유, 시작 버튼 등장. 일반 창문은 630ms 열기·540ms 유지·630ms 닫기, 캐릭터 창문은 600ms·1800ms·600ms와 내부 캐릭터 내밀기/숨기기. |
| P2 | 일러스트 외부 발광과 8방향 광선, 2.4초 부유, 물음표 독립 튕김. 카드 원형 리빌과 문구별 페이드업, 제목 오버슈트, 점선의 왼쪽 기준 확장. |
| P3 | 1.15/1.27/1.39/1.51초 카드 순차 등장, 0.2초 후 숫자 롤링, 자릿수별 0.95초부터 0.17초 증가, 마지막 자릿수 종료 때 숫자 팝. |
| P4 | 제목 단어별 키프레임, 위/아래 시계 판의 ease-in/ease-out, 2.2초부터 콜론의 밝기 유지·전환 반복. |
| P5 | 동일 카드가 이동·회전 해제된 후 높이 확장 및 본문 노출. 짧은 전문은 중앙, 긴 전문은 상단에서 펼치며 날짜 고정과 사진/본문 내부 스크롤·스크롤바를 제공한다. 닫을 때 높이 축소 후 원위치·기울기로 복귀한다. |
| P6 | 봉투 부유→곡선 비행→투입구 하단 클리핑, 우체통 back-out 등장·클로즈업, 안내 제목 소멸, 셔터의 상단 기준 닫힘→열쇠구멍 팝, 감쇠 흔들림·별 모양 파티클·링. |
| P7 | 우체통에서 주변 장면으로 카메라 줌아웃, 배경 장면 하강의 이징, 우체통 발광과 주변 빛의 호흡, 비행과 반복 부유 연결. |

Android 17 에뮬레이터에서 P2의 빛 버스트와 최종 상태, P5의 짧은/긴 전문과 닫기 복귀, P6의 봉투 비행·투입·셔터·봉인 완료, P7의 비행과 최종 상태를 확인했다. 보완 후 디버그 앱 빌드·릴리스 Kotlin 컴파일·wrapup ktlint·단위 테스트 6개가 통과했다. HTML 필터는 Compose Canvas로 그리므로 브라우저 필터의 픽셀 결과와 완전히 같음을 보장하는 검증은 아니다.

## Android Studio 실행

연말결산 아이콘 사용 중에는 `DefaultLauncher` 별칭이 비활성화된다. Android Studio의 `Default Activity` 실행은 이 별칭을 선택해 `Activity class ...DefaultLauncher does not exist` 오류가 날 수 있다. 빌드 오류가 아니라 실행 대상 오류다.

`app` 실행 설정에서 Run > Edit Configurations > app > Launch를 Specified Activity로 바꾸고 `com.hilingual.presentation.main.MainActivity`를 지정한다. Module은 동기화된 앱 모듈을 선택한다. 모듈 목록이 비어 있으면 Gradle Sync 오류를 먼저 해결한다. 별도 실행 설정이나 앱 재설치 없이 아이콘 상태에 관계없이 실행할 수 있다.

## HTML 전체 화면 재점검 (2026-12-02)

대상은 `연말결산/hilingual-2026-html/android`의 8개 HTML과 공통 눈 가이드다. 탭 재생, `intro=skip`, 창문 번호 라벨 등 HTML 미리보기 전용 기능은 앱 요구사항으로 옮기지 않는다.

| 화면 | 대조 결과 |
| --- | --- |
| P1 표지 | 달·달빛에 이어, 도입부의 검은 하늘→파란 하늘 그라데이션 이동, 말풍선 꼬리, 집 주변 및 현관의 빛 누락을 보완했다. 창문 색·테두리·여닫힘은 앞선 수정 내용을 유지한다. |
| P2 유형 카드 | 일러스트 팝·흔들림·글로우·8방향 광선, 카드 원형 리빌, 문구 순차 등장, 점선 확장, 물음표 튕김과 반복 부유가 구현돼 있다. HTML은 Fresh Start 예시이며 앱은 작성량에 따른 유형 데이터를 사용한다. |
| P3 수치 | 제목 단어별 등장, 카드 순차 등장, 자릿수 롤링 및 종료 팝을 유지한다. 수치는 모델을 사용하며 글자 수의 K 표기와 연속 작성일 Days 단위는 앱 표시 정책을 유지한다. |
| P4 시간 | 최신 GUI에 맞춰 원형 히스토그램을 제거했다. 평균 시간 플립은 display_en_50을 사용하고, 콜론 깜빡임과 P5 공통 일기 카드를 유지한다. 배경·아이콘은 서버 시간 유형에 따라 바뀐다. |
| P5 일기 | 안내 말풍선 꼬리 누락과 HTML 대비 작은 안내 글꼴을 보완했다. 짧은/긴 카드 열기·복귀, 날짜 고정 및 사진·본문 내부 스크롤은 유지한다. 사진은 모델의 URL이 있을 때 표시하며 현재 기본 Fake에는 없다. |
| P6 안내·봉인 | 두 반짝이의 시차 반복, 봉투 비행·투입구 클리핑, 우체통 등장·클로즈업, 셔터·열쇠구멍·흔들림·링·파티클과 완료 문구가 구현돼 있다. |
| P7 엔딩 | 상단 초승달이 빠져 있어 추가했다. 고정된 화면 좌표에 있던 달빛을 달과 같은 카메라/배경 이동 레이어로 옮겼다. 줌아웃·배경 이동, 캐릭터 비행·부유, 문구·버튼 순차 등장과 무기록 분기는 유지한다. |
| 공통 눈·별 | 눈의 크기·속도·밀도·흔들림과 단일 레이어 유지, 접근성 모션 비활성화, 별 반짝임이 반영돼 있다. |

HTML의 고정 좌표는 화면 크기·시스템 인셋에 맞게 Compose 레이아웃으로 조정한다. SVG/CSS 필터와 네이티브 이미지·Canvas의 빛/파티클은 표현 방식이 달라 픽셀 단위 동일성을 의미하지 않는다. 실제 운영 API 응답·Remote Config 전달·일기 사진 URL은 별도 환경에서 최종 검증한다.

보완 후 `:app:assembleDebug`, `:presentation:wrapup:ktlintCheck`, 기존 단위 테스트 6개가 통과했다. 에뮬레이터에서 P1~P7 및 무기록·최고 단계·낮은 작성량·봉인 완료를 포함한 12개 완성 상태를 확인했다. 추가로 P1 도입부 하늘·달, P5 짧은/긴 일기 열기·내부 스크롤·닫기 복귀, P7 배경 이동 및 달의 최종 위치를 캡처해 확인했다. 사진 URL이 있는 일기와 실제 API 연동을 검증했다는 의미는 아니다.
