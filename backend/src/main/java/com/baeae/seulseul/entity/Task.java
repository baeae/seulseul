package com.baeae.seulseul.entity;

import com.baeae.seulseul.exception.BasicException;
import com.baeae.seulseul.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.MonthDay;
import java.time.temporal.ChronoUnit;


@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Task extends BaseEntity {

    private static final int TITLE_MAX_LENGTH = 100;
    private static final int TYPE_MAX_LENGTH = 10;
    private static final int DEFAULT_REMIND_BEFORE_DAYS = 7;
    private static final int SOON_DAYS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // 카테고리가 지워지면 NULL
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(length = TYPE_MAX_LENGTH, nullable = false)
    private TaskType type;

    @Column(length = TITLE_MAX_LENGTH, nullable = false)
    private String title;

    private String memo;

    // ONCE(할 일)
    private LocalDate dueDate;
    private LocalDateTime completedAt;

    // REPEAT(반복하는 일)
    private Integer intervalDays;
    private LocalDate lastDoneDate;

    // DAY(챙길 날)
    private LocalDate eventDate;
    private Boolean yearly;
    private Integer remindBeforeDays;

    private Task(Member member, Category category, TaskType type, String title, String memo) {
        this.member = member;
        this.category = category;
        this.type = type;
        this.title = title;
        this.memo = memo;
    }

    public static Task createOnce(Member member, Category category, String title, String memo,
                                  LocalDate dueDate) {
        Task task = new Task(member, category, TaskType.ONCE, title, memo);
        task.dueDate = dueDate;
        return task;
    }

    public static Task createRepeat(Member member, Category category, String title, String memo,
                                    int intervalDays, LocalDate lastDoneDate) {
        Task task = new Task(member, category, TaskType.REPEAT, title, memo);
        task.intervalDays = intervalDays;
        task.lastDoneDate = lastDoneDate;
        return task;
    }

    public static Task createDay(Member member, Category category, String title, String memo,
                                 LocalDate eventDate, boolean yearly, Integer remindBeforeDays) {
        Task task = new Task(member, category, TaskType.DAY, title, memo);
        task.eventDate = eventDate;
        task.yearly = yearly;
        task.remindBeforeDays = (remindBeforeDays != null) ? remindBeforeDays : DEFAULT_REMIND_BEFORE_DAYS;
        return task;
    }

    // 다음에 챙길 날
    public LocalDate nextDate(LocalDate today) {
        return switch (type) {
            case ONCE -> dueDate;
            case REPEAT -> nextRepeatDate(today);
            case DAY -> nextEventDate(today);
        };
    }

    //남은일수
    public long daysLeft(LocalDate today) {
        return ChronoUnit.DAYS.between(today, nextDate(today));
    }

    public TaskStatus status(LocalDate today) {
        long daysLeft = daysLeft(today);

        if (daysLeft < 0) return TaskStatus.LATE;
        else if (daysLeft == 0) return TaskStatus.TODAY;
        else if (daysLeft <= soonDays()) return TaskStatus.SOON;
        else return TaskStatus.RELAXED;
    }

    private int soonDays() {
        if (type == TaskType.DAY) return remindBeforeDays;
        else return SOON_DAYS;
    }

    private LocalDate nextEventDate(LocalDate today) {
        if (!yearly) return eventDate;

        MonthDay monthDay = MonthDay.from(eventDate);

        LocalDate localDate = monthDay.atYear(today.getYear());

        if (localDate.isBefore(today)) return monthDay.atYear(today.getYear() + 1);

        return localDate;
    }

    private LocalDate nextRepeatDate(LocalDate today) {
        if (lastDoneDate == null) return today;

        return lastDoneDate.plusDays(intervalDays);
    }

    public boolean isOnHome(LocalDate today) {
        return switch (type) {
            case ONCE -> completedAt == null;
            case REPEAT -> true;
            case DAY -> yearly || !eventDate.isBefore(today);
        };
    }

    public void complete(LocalDateTime now) {
        checkOnce();
        this.completedAt = now;
    }

    public void cancelComplete() {
        checkOnce();
        this.completedAt = null;
    }

    private void checkOnce() {
        if (type != TaskType.ONCE) throw new BasicException(ErrorCode.ONLY_ONCE_CAN_COMPLETE);
    }

    public void recordDone(LocalDate doneDate) {
        checkRepeat();
        if (lastDoneDate == null || doneDate.isAfter(lastDoneDate)) this.lastDoneDate = doneDate;
    }

    private void checkRepeat() {
        if (type != TaskType.REPEAT) throw new BasicException(ErrorCode.ONLY_REPEAT_CAN_LOG);
    }

    public void resetLastDoneDate(LocalDate latestDoneDate) {
        checkRepeat();
        this.lastDoneDate = latestDoneDate;
    }

    public void checkOwner(Long memberId) {
        if (!member.getId().equals(memberId)) throw new BasicException(ErrorCode.NOT_TASK_OWNER);
    }

    public double lateRatio(LocalDate today) {
        checkRepeat();
        return (double)-daysLeft(today) / intervalDays;
    }

    // 주기 바꾸기 (기록은 그대로)
    public void changeInterval(int intervalDays) {
        checkRepeat();
        this.intervalDays = intervalDays;
    }

}
