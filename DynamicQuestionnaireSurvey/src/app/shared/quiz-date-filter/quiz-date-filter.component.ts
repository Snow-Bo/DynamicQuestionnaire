import { Component, Input, Output, EventEmitter } from '@angular/core';

const dateLabel = new Intl.DateTimeFormat('zh-TW', { dateStyle: 'full', timeZone: 'UTC' });

function calendarDate(year: number, month: number, day: number): Date {
  const date = new Date(0);
  date.setUTCFullYear(year, month, day);
  return date;
}

function today(): Date {
  const now = new Date();
  return calendarDate(now.getFullYear(), now.getMonth(), now.getDate());
}

function parseQuizDate(value: string): Date | null {
  const parts = value.trim().match(/^(\d{4})([-/])(\d{1,2})\2(\d{1,2})$/);
  if (!parts) return null;

  const year = Number(parts[1]);
  const month = Number(parts[3]) - 1;
  const day = Number(parts[4]);
  const date = calendarDate(year, month, day);

  return year >= 1 && date.getUTCFullYear() === year && date.getUTCMonth() === month && date.getUTCDate() === day
    ? date
    : null;
}

function quizDateKey(date: Date): string {
  return date.toISOString().split('T')[0];
}

export function parseQuizDateRange(
  startText: string,
  endText: string
): { startDate?: string; endDate?: string } | { error: string } {
  const start = parseQuizDate(startText);
  const end = parseQuizDate(endText);
  if ((startText.trim() && !start) || (endText.trim() && !end)) {
    return { error: '請輸入有效的日期，格式為 YYYY/MM/DD。' };
  }
  if (start && end && start > end) {
    return { error: '結束日期不可早於開始日期。' };
  }
  return {
    startDate: start ? quizDateKey(start) : undefined,
    endDate: end ? quizDateKey(end) : undefined
  };
}

interface CalendarDay {
  date: Date;
  key: string;
  label: string;
  outsideMonth: boolean;
  disabled: boolean;
}

@Component({
  selector: 'app-quiz-date-filter',
  standalone: true,
  templateUrl: './quiz-date-filter.component.html',
  styleUrl: './quiz-date-filter.component.scss'
})
export class QuizDateFilterComponent {
  @Input({ required: true }) inputId = '';
  @Input({ required: true }) label = '';
  @Input() value = '';
  @Output() valueChange = new EventEmitter<string>();

  readonly weekdays = ['日', '一', '二', '三', '四', '五', '六'];
  activeDate = today();
  weeks: CalendarDay[][] = [];

  get monthLabel(): string {
    return this.activeDate.getUTCFullYear() + '年' + (this.activeDate.getUTCMonth() + 1) + '月';
  }

  get selectedKey(): string | null {
    const selected = parseQuizDate(this.value);
    return selected ? quizDateKey(selected) : null;
  }

  readonly currentDay = today;

  prepareCalendar(event: Event): void {
    if ('newState' in event && event.newState === 'open') {
      this.showDate(parseQuizDate(this.value) ?? today());
    }
  }

  focusActiveDay(popup: HTMLElement): void {
    requestAnimationFrame(() => {
      if (popup.matches(':popover-open')) {
        popup.querySelector<HTMLButtonElement>('.calendar-day[tabindex="0"]')?.focus({ preventScroll: true });
      }
    });
  }

  changeMonth(offset: number): void {
    const year = this.activeDate.getUTCFullYear();
    const month = this.activeDate.getUTCMonth() + offset;
    const endOfMonth = calendarDate(year, month + 1, 0).getUTCDate();
    this.showDate(calendarDate(year, month, Math.min(this.activeDate.getUTCDate(), endOfMonth)));
  }

  moveFocus(event: KeyboardEvent, popup: HTMLElement): void {
    const weekday = this.activeDate.getUTCDay();
    const dayOffsets: Record<string, number> = {
      ArrowLeft: -1,
      ArrowRight: 1,
      ArrowUp: -7,
      ArrowDown: 7,
      Home: -weekday,
      End: 6 - weekday
    };
    if (event.key === 'PageUp' || event.key === 'PageDown') {
      this.changeMonth(event.key === 'PageUp' ? -1 : 1);
    } else if (Object.hasOwn(dayOffsets, event.key)) {
      this.showDate(calendarDate(this.activeDate.getUTCFullYear(), this.activeDate.getUTCMonth(),
        this.activeDate.getUTCDate() + dayOffsets[event.key]));
    } else {
      return;
    }
    event.preventDefault();
    this.focusActiveDay(popup);
  }

  choose(date: Date | null, popup: HTMLElement, trigger: HTMLButtonElement): void {
    this.valueChange.emit(date ? quizDateKey(date).replaceAll('-', '/') : '');
    popup.hidePopover();
    trigger.focus();
  }

  private showDate(date: Date): void {
    const year = date.getUTCFullYear();
    const month = date.getUTCMonth();
    if (year < 1 || year > 9999) return;

    const firstWeekday = calendarDate(year, month, 1).getUTCDay();
    this.activeDate = date;
    this.weeks = Array.from({ length: 6 }, (_, week) =>
      Array.from({ length: 7 }, (_, weekday) => {
        const day = calendarDate(year, month, 1 - firstWeekday + week * 7 + weekday);
        const dayYear = day.getUTCFullYear();
        return {
          date: day,
          key: quizDateKey(day),
          label: dateLabel.format(day),
          outsideMonth: day.getUTCMonth() !== month,
          disabled: dayYear < 1 || dayYear > 9999
        };
      })
    );
  }
}
