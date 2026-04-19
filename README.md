# 📋 Task Manager - Ứng dụng Quản lý Lịch trình

## 📱 Giới thiệu
Task Manager là ứng dụng quản lý lịch trình cá nhân được phát triển bằng **Java** trên nền tảng **Android**, sử dụng kiến trúc **MVVM** và **Room Database**. Ứng dụng giúp người dùng quản lý công việc, theo dõi tiến độ và nhận thông báo nhắc nhở.

## 🏗️ Kiến trúc & Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Kiến trúc | MVVM (Model-View-ViewModel) |
| Ngôn ngữ | Java 17 |
| Database | Room Persistence Library |
| UI | Material Design Components |
| Charts | MPAndroidChart |
| Notifications | AlarmManager + WorkManager |
| Data Binding | ViewBinding |
| Serialization | Gson |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 34 (Android 14) |

## ✨ Tính năng

### Tính năng chính (Core Features)
- ✅ **CRUD công việc**: Thêm, sửa, xóa công việc
- 🎨 **Phân loại ưu tiên**: Cao (Đỏ), Trung bình (Vàng), Thấp (Xanh)
- 📊 **Trạng thái**: Đang làm, Đã xong, Quá hạn (tự động cập nhật)
- 📁 **Quản lý danh mục**: Học tập, Việc nhà, Công việc, Cá nhân... (tùy chỉnh)
- 📅 **Lịch trình trực quan**: Calendar View hiển thị công việc theo ngày
- 🔔 **Thông báo nhắc nhở**: AlarmManager + WorkManager, hỗ trợ nhắc trước 5/15/30/60 phút
- ✅ **Subtasks**: Công việc con cho mỗi task

### Tính năng nâng cao
- 📈 **Thống kê hiệu suất**: PieChart + BarChart (7 ngày gần nhất)
- 🔍 **Tìm kiếm & Lọc**: Theo tên, ưu tiên, ngày
- 🌙 **Dark Mode**: Chuyển đổi sáng/tối
- 🔄 **Recurring Tasks**: Lặp lại hàng ngày/tuần/tháng
- 💾 **Export/Import**: Backup dữ liệu ra JSON
- ↩️ **Undo Delete**: Snackbar hoàn tác khi xóa nhầm
- 👋 **Onboarding**: Màn hình giới thiệu lần đầu
- ⚙️ **Settings**: Tùy chỉnh nhắc nhở mặc định, theme

## 📂 Cấu trúc Project

```
app/src/main/java/com/example/taskmanager/
├── TaskManagerApp.java          # Application class
├── MainActivity.java            # Main Activity + Bottom Navigation
├── model/
│   ├── Task.java               # Entity công việc
│   ├── Category.java           # Entity danh mục
│   ├── SubTask.java            # Entity công việc con
│   ├── TaskWithDetails.java    # POJO cho JOIN query
│   └── ExportData.java         # Wrapper cho export/import
├── database/
│   ├── AppDatabase.java        # Room Database singleton
│   ├── TaskDao.java            # Data Access Object - Task
│   ├── CategoryDao.java        # Data Access Object - Category
│   └── SubTaskDao.java         # Data Access Object - SubTask
├── repository/
│   └── TaskRepository.java     # Repository pattern
├── viewmodel/
│   └── TaskViewModel.java      # ViewModel (MVVM)
├── adapter/
│   ├── TaskAdapter.java        # RecyclerView adapter - Task list
│   ├── CategoryAdapter.java    # RecyclerView adapter - Category
│   ├── SubTaskAdapter.java     # RecyclerView adapter - SubTask
│   └── OnboardingAdapter.java  # ViewPager2 adapter
├── fragment/
│   ├── DashboardFragment.java  # Trang chủ
│   ├── CalendarFragment.java   # Lịch trình
│   ├── StatisticsFragment.java # Thống kê
│   └── SettingsFragment.java   # Cài đặt
├── activity/
│   ├── AddEditTaskActivity.java    # Thêm/sửa task
│   ├── OnboardingActivity.java     # Onboarding
│   ├── CategoryManagerActivity.java # Quản lý danh mục
│   └── SearchActivity.java         # Tìm kiếm
├── worker/
│   └── ReminderWorker.java     # WorkManager cho recurring tasks
├── receiver/
│   ├── NotificationReceiver.java # Nhận thông báo
│   └── BootReceiver.java        # Reschedule sau reboot
└── utils/
    ├── Constants.java           # Hằng số
    ├── DateUtils.java           # Xử lý ngày tháng
    ├── NotificationHelper.java  # Quản lý thông báo
    └── ExportImportHelper.java  # Export/Import JSON
```

## 🚀 Hướng dẫn cài đặt

### Yêu cầu
- Android Studio Hedgehog (2023.1.1) trở lên
- JDK 17
- Android SDK 34
- Gradle 8.1+

### Các bước
1. Clone hoặc giải nén project
2. Mở Android Studio → **File → Open** → chọn thư mục `TaskManager`
3. Đợi Gradle sync hoàn tất
4. Chọn thiết bị/emulator (Android 8.0+)
5. Nhấn **Run** (▶️)

### Lưu ý
- Cấp quyền **Thông báo** khi được hỏi (Android 13+)
- Cấp quyền **Exact Alarm** trong Settings nếu cần (Android 12+)

## 🎯 User Flow

1. **Lần đầu mở app** → Onboarding 3 màn hình giới thiệu
2. **Dashboard** → Hiển thị công việc hôm nay, lọc theo tab
3. **Nhấn nút "+"** → Nhập thông tin task → Lưu
4. **Đến giờ hẹn** → Thông báo rung + hiển thị
5. **Hoàn thành task** → Tích checkbox → Cập nhật thống kê
6. **Vuốt trái** → Xóa task (có nút Hoàn tác)
7. **Calendar** → Xem task theo ngày trên lịch
8. **Statistics** → Xem PieChart + BarChart

## 📊 Database Schema (ERD)

```
┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│   tasks     │     │  categories  │     │  subtasks   │
├─────────────┤     ├──────────────┤     ├─────────────┤
│ id (PK)     │──┐  │ id (PK)      │  ┌──│ id (PK)     │
│ title       │  │  │ name         │  │  │ taskId (FK) │
│ description │  └─▶│ colorHex     │  │  │ title       │
│ priority    │     │ icon         │  │  │ isCompleted │
│ status      │     │ createdAt    │  │  │ sortOrder   │
│ categoryId  │◀────│              │  │  │             │
│ createdAt   │     └──────────────┘  │  └─────────────┘
│ dueDate     │───────────────────────┘
│ reminderTime│
│ recurringType│
│ isCompleted │
│ completedAt │
│ notes       │
└─────────────┘
```

## 👨‍💻 Tác giả
Bài tập lớn môn Lập trình Android

## 📄 License
MIT License
