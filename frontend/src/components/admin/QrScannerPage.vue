<script setup lang="ts">
import { PhCheckCircle, PhWarningCircle, PhCamera } from '@phosphor-icons/vue';
import { ref, onMounted, onUnmounted } from 'vue';
import { BrowserMultiFormatReader } from '@zxing/browser';
import { purchasesApi } from '@/services';
import type { ApiError } from '@/types';

type ScanState = 'scanning' | 'success' | 'error';

const videoEl = ref<HTMLVideoElement | null>(null);
const state = ref<ScanState>('scanning');
const message = ref('Inquadra il QR code del biglietto');
const reader = ref<BrowserMultiFormatReader | null>(null);
let processing = false;

// A ticket just accepted often stays in front of the camera. It is ignored until it
// has been out of view for this long, so a later attempt to reuse it is still refused.
const OUT_OF_VIEW_MS = 2000;
let acceptedCode = '';
let acceptedLastSeen = 0;

function onScan(code: string) {
  if (code === acceptedCode) {
    const stillInView = Date.now() - acceptedLastSeen < OUT_OF_VIEW_MS;
    acceptedLastSeen = Date.now();
    if (stillInView) return;
  }
  validateCode(code);
}

async function validateCode(code: string) {
  if (processing) return;
  processing = true;
  try {
    const { eventName, ticketTypeName } = await purchasesApi.validateByCode(code);
    acceptedCode = code;
    acceptedLastSeen = Date.now();
    showResult('success', `Biglietto validato — ${eventName} (${ticketTypeName})`);
  } catch (err) {
    const { status } = err as ApiError;
    if (status === 409) {
      showResult('error', 'Già validato — accesso negato');
    } else if (status === 404) {
      showResult('error', 'QR non valido');
    } else {
      showResult('error', 'Validazione fallita');
    }
  }
}

function showResult(s: ScanState, msg: string) {
  state.value = s;
  message.value = msg;
  setTimeout(() => {
    state.value = 'scanning';
    message.value = 'Inquadra il QR code del biglietto';
    processing = false;
  }, 2500);
}

onMounted(async () => {
  if (!videoEl.value) return;
  reader.value = new BrowserMultiFormatReader();
  try {
    await reader.value.decodeFromVideoDevice(undefined, videoEl.value, (result) => {
      if (result) onScan(result.getText());
    });
  } catch {
    showResult('error', 'Permesso camera negato o non disponibile');
    processing = false;
  }
});

onUnmounted(() => {
  if (videoEl.value) videoEl.value.srcObject = null;
});
</script>

<template>
  <div>
    <div class="mb-8">
      <h2 class="text-3xl font-bold text-base-content">Scanner QR</h2>
      <p class="mt-1 text-base-content/60">Valida biglietti all'ingresso</p>
    </div>

    <div class="flex justify-center">
      <div class="w-full max-w-md">
        <div
          :class="[
            'relative overflow-hidden rounded-2xl border-4 transition-colors duration-300',
            state === 'success' ? 'border-success' : state === 'error' ? 'border-error' : 'border-base-300',
          ]"
        >
          <video ref="videoEl" class="w-full" autoplay muted playsinline />

          <div
            :class="[
              'absolute inset-0 flex flex-col items-center justify-center gap-3 transition-opacity duration-300',
              state === 'scanning' ? 'opacity-0' : 'opacity-100 bg-base-100/90',
            ]"
          >
            <PhCheckCircle v-if="state === 'success'" class="text-success" :size="64" weight="fill" />
            <PhWarningCircle v-if="state === 'error'" class="text-error" :size="64" weight="fill" />
            <p class="px-4 text-center font-semibold">{{ message }}</p>
          </div>
        </div>

        <div class="mt-4 flex items-center gap-2 text-sm text-base-content/50">
          <PhCamera :size="16" />
          <span>{{ message }}</span>
        </div>
      </div>
    </div>
  </div>
</template>
