# Task sync

대학생이 여러 전공 강의의 **과제 마감일을 한눈에 확인하고 관리**하며, 마감 임박 알림으로 제출 누락을 방지하는 Android 앱입니다.

- 학번 / 이름: 2025621008 / 김예찬
- 과목: JEIU 안드로이드 앱 개발 (학기말 바이브코딩 과제)
- GitHub: https://github.com/star057-ic/task-sync

## 주요 기능

| 기능 | 설명 |
|---|---|
| 과목 목록 | 등록된 과목을 가로 카드로 표시합니다. 카드에는 과목명, 교수명, 강의실과 함께 **가장 가까운 마감 과제**와 남은 과제 개수가 나옵니다. 카드를 꾹 누르면 과목과 포함된 과제를 삭제할 수 있습니다. |
| 과제 등록 | 과목명, 교수명, 과제명, 과제 내용, 마감일을 입력해 Room DB에 저장합니다. 같은 이름의 과목이 있으면 그 과목에 과제가 추가됩니다. |
| 과제 목록 | 선택한 과목의 과제를 마감일 순으로 표시합니다. 체크박스로 완료 여부를 바꾸면 즉시 DB에 저장됩니다. |
| 과제 수정 | 과제 카드를 누르면 제목, 내용, 마감일을 수정할 수 있습니다. |
| 마감 임박 | 완료하지 않은 과제 중 **3일 이내** 마감인 과제를 모아 보여주고, 남은 시간을 표시합니다. |
| 마감 알림 | 앱을 열 때 한 번, 이후 12시간마다 마감 임박 과제가 있으면 알림을 보냅니다. 마감 임박 화면의 `알림 테스트` 버튼으로 바로 확인할 수 있습니다. |

## 화면 구성과 이동

| 화면 | 클래스 |
|---|---|
| 과목 목록 | `SubjectListFragment` |
| 과제 목록 | `AssignmentListFragment` |
| 과제 등록 / 수정 | `AssignmentAddFragment` |
| 마감 임박 | `ReminderFragment` |

```
과목 목록 ─(과목 카드 터치)→ 과제 목록 ─(+ 버튼)→ 과제 등록 ─(등록하기)→ 과제 목록
    │                              └─(과제 카드 터치)→ 과제 수정 ─(수정하기)→ 과제 목록
    └─(마감 임박 버튼)→ 마감 임박
```

## 데이터베이스 (Room, `task_sync_db`)

- `subject`: `id`(PK), `subjectName`, `professorName`, `roomNumber`
- `assignment`: `id`(PK), `subjectId`(FK → subject, 삭제 시 CASCADE), `title`, `content`, `dueDate`(yyyy-MM-dd), `isCompleted`(0/1)

## 개발 환경 및 기술

- 언어 / UI: Kotlin, Android XML Layout, View Binding, Material Components
- 구조: Single Activity + Navigation Component (Fragment 4개)
- 데이터: Room, Kotlin Coroutines / Flow
- 알림: WorkManager, NotificationManager
- 목록: RecyclerView (ListAdapter, DiffUtil, PagerSnapHelper)
- 빌드: Gradle 9.3.1, Android Gradle Plugin 9.1.1, JDK 21
- 대상: minSdk 28 / targetSdk 36 / compileSdk 37
- 개발에 사용한 AI 도구: Claude (코드 작성, 오류 해결), Gemini (기획안 작성 보조)

## 설치 및 실행 방법

1. Android Studio를 설치합니다. AGP 9.1.1을 지원하는 최신 버전이어야 하고, 오래된 버전이면 프로젝트를 여는 단계에서 오류가 날 수 있습니다.
2. 저장소를 내려받습니다.

   ```bash
   git clone https://github.com/star057-ic/task-sync.git
   ```

3. Android Studio에서 `Open`으로 내려받은 `task-sync` 폴더를 열고, Gradle Sync가 끝날 때까지 기다립니다.
4. 에뮬레이터(API 28 이상) 또는 USB 디버깅을 켠 실제 기기를 선택하고 `Run 'app'`을 누릅니다.
5. Android 13 이상에서는 알림 권한이 필요합니다. 마감 임박 화면에서 `알림 테스트`를 누르면 권한 창이 뜨니 허용해 주세요.

APK로 만들려면 `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`를 사용합니다.

## 사용 방법

1. 과목 목록 화면에서 `+` 버튼을 눌러 첫 과제를 등록합니다. 과목은 과제를 등록할 때 함께 만들어집니다.
2. 과목 카드를 누르면 그 과목의 과제 목록으로 이동하고, 체크박스로 완료 처리를 합니다.
3. 마감일을 오늘부터 3일 이내로 등록한 뒤 `마감 임박` 버튼으로 임박 과제를 확인합니다.

## 프로젝트 구조

```
app/src/main/java/com/jeiu/tasksync/
├── MainActivity.kt              # 화면 컨테이너, 알림 작업 예약
├── DeadlineReminderWorker.kt    # 마감 임박 알림 (WorkManager)
├── adapter/                     # SubjectAdapter, AssignmentAdapter, ReminderAdapter
├── DAO/                         # SubjectDao, AssignmentDao
├── data/                        # Subject, Assignment, ReminderItem, SubjectSummary, TaskSyncDatabase
└── Fragment/                    # 화면 4개
app/src/main/res/                # layout, navigation, values(colors, themes)
```

## 중간고사 기획안 대비 변경 사항

| 항목 | 기획안 | 최종 구현 | 이유 |
|---|---|---|---|
| 마감 임박 기준 | 오늘 또는 내일 | 3일 이내 | 하루 전 알림만으로는 준비 시간이 부족하다고 판단 |
| 마감일 저장 | 날짜와 시각 | 날짜만 저장 | 구현 단순화, 남은 시간은 마감일 23:59 기준으로 계산 |
| 알림 방식 | BroadcastReceiver | WorkManager | 앱이 꺼져 있어도 주기적으로 실행하기 위해 |
| 교수명 입력 | 과목 등록 시 입력 | 과제 등록 화면에서 함께 입력 | 별도 과목 등록 화면 없이 흐름을 단순화 |
| 화면 디자인 | 와이어프레임의 세로 목록 | 가로 카드(한 장씩 넘기기) | 와이어프레임의 카드 형태를 반영 |
| Repository / ViewModel | 선택 사항으로 계획 | 미사용 | Fragment에서 DAO를 직접 호출 |

## 미구현 및 향후 개선

- 과제 삭제, 과목 정보(과목명, 교수명, 강의실) 수정 기능
- 강의실 입력 (DB 컬럼은 있으나 입력 화면 없음)
- 마감 시각 입력과 시각 기준 알림
- Repository / ViewModel 도입

## 보안 및 개인정보

이 프로젝트에는 API Key, 비밀번호 등 민감한 정보가 없으며, 개인 설정 파일(`local.properties`)은 저장소에 포함하지 않았습니다.
