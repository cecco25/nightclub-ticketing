<script setup lang="ts">
import { ref } from 'vue';

interface Props {
  title: string;
  open?: boolean;
  loading?: boolean;
  submitLabel?: string;
}

withDefaults(defineProps<Props>(), {
  submitLabel: 'Salva',
});

defineEmits<{
  submit: [];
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
    <div class="modal-box w-11/12 max-w-lg">
      <h3 class="mb-4 text-lg font-bold text-primary">{{ title }}</h3>

      <slot />

      <div class="modal-action mt-6">
        <button class="btn btn-ghost" @click="$emit('cancel')">Annulla</button>
        <button class="btn btn-primary" :disabled="loading" @click="$emit('submit')">
          <span v-if="loading" class="loading loading-sm loading-spinner"></span>
          {{ submitLabel }}
        </button>
      </div>
    </div>
    <form method="dialog" class="modal-backdrop">
      <button>chiudi</button>
    </form>
  </dialog>
</template>
