import { ref } from 'vue';

export interface Toast {
  id: number;
  type: 'success' | 'error';
  message: string;
  duration?: number;
}

const MAX_TOASTS = 5;
let toastId = 0;
const toasts = ref<Toast[]>([]);
const timers = new Map<number, ReturnType<typeof setTimeout>>();

function dismiss(id: number) {
  toasts.value = toasts.value.filter((t) => t.id !== id);
  const timer = timers.get(id);
  if (timer) {
    clearTimeout(timer);
    timers.delete(id);
  }
}

export function useToast() {
  function show(type: Toast['type'], message: string, duration = 3000) {
    const id = ++toastId;

    if (toasts.value.length >= MAX_TOASTS) {
      toasts.value.shift();
    }

    const toast: Toast = { id, type, message, duration };
    toasts.value.push(toast);

    if (duration > 0) {
      const timer = setTimeout(() => dismiss(id), duration);
      timers.set(id, timer);
    }
  }

  return { toasts, show, dismiss };
}
