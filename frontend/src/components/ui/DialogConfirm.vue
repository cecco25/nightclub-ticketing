<script setup lang="ts">
import { ref } from 'vue';

interface Props {
  title?: string;
  message?: string;
  confirmLabel?: string;
  cancelLabel?: string;
}

withDefaults(defineProps<Props>(), {
  title: 'Conferma',
  message: 'Sei sicuro?',
  confirmLabel: 'Conferma',
  cancelLabel: 'Annulla',
});

defineEmits<{
  confirm: [];
  cancel: [];
}>();

const dialog = ref<HTMLDialogElement | null>(null);

defineExpose({
  showModal: () => dialog.value?.showModal(),
  close: () => dialog.value?.close(),
});
</script>

<template>
  <dialog ref="dialog" class="modal">
    <div class="modal-box">
      <h3 class="mb-2 text-lg font-bold">{{ title }}</h3>
      <p class="text-base-content/70">{{ message }}</p>
      <div class="modal-action">
        <button class="btn btn-ghost" @click="$emit('cancel')">{{ cancelLabel }}</button>
        <button class="btn btn-error" @click="$emit('confirm')">{{ confirmLabel }}</button>
      </div>
    </div>
    <form method="dialog" class="modal-backdrop">
      <button>chiudi</button>
    </form>
  </dialog>
</template>
