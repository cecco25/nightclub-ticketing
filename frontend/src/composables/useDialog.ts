import { ref } from 'vue';

export function useDialog(onOpen?: () => void) {
  const dialog = ref<HTMLDialogElement | null>(null);

  function open() {
    onOpen?.();
    dialog.value?.showModal();
  }

  function close() {
    dialog.value?.close();
  }

  return { dialog, open, close };
}
