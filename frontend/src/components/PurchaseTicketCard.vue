<script setup lang="ts">
import { ref } from 'vue';
import { formatDateTime } from '@/utils/formatters';
import { getStatusBadgeClass } from '@/utils/ui';
import type { PurchaseResponse } from '@/types';

interface Props {
  purchase: PurchaseResponse;
  qrCode?: string;
}

defineProps<Props>();

const showQrModal = ref(false);
</script>

<template>
  <article
    class="group relative rounded-xl border border-base-content/10 bg-base-100 shadow-md transition-all hover:border-primary/40 hover:shadow-xl"
  >
    <!-- Top accent bar -->
    <div
      class="absolute top-0 left-0 right-0 h-1.5 rounded-t-xl bg-linear-to-r from-primary via-secondary to-accent"
    ></div>

    <div class="flex flex-col sm:flex-row">
      <!-- LEFT (main): Event & details -->
      <div class="flex-1 p-6 pt-7">
        <div class="mb-4">
          <span class="text-[10px] font-semibold uppercase tracking-[0.2em] text-primary">
            Biglietto
          </span>
          <h3
            class="mt-1 text-xl font-bold leading-tight text-base-content group-hover:text-primary transition-colors"
          >
            {{ purchase.eventName || '—' }}
          </h3>
          <p class="mt-1 text-sm text-base-content/60">
            {{ purchase.ticketTypeName || '—' }}
          </p>
        </div>

        <!-- Details grid -->
        <dl class="grid grid-cols-3 gap-4 mb-4">
          <div>
            <dt class="text-[10px] uppercase tracking-wider text-base-content/50">Prezzo</dt>
            <dd class="mt-0.5 font-bold text-base text-primary">€{{ purchase.totalAmount }}</dd>
          </div>
          <div>
            <dt class="text-[10px] uppercase tracking-wider text-base-content/50">Qtà</dt>
            <dd class="mt-0.5 font-bold text-base text-base-content">
              {{ purchase.quantity || 1 }}
            </dd>
          </div>
          <div>
            <dt class="text-[10px] uppercase tracking-wider text-base-content/50">Data</dt>
            <dd class="mt-0.5 text-sm font-medium text-base-content">
              {{ formatDateTime(purchase.paymentDate, 'date') }}
            </dd>
          </div>
        </dl>

        <!-- Status -->
        <span
          :class="['badge badge-sm font-medium', getStatusBadgeClass(purchase.status)]"
        >
          {{ purchase.status }}
        </span>
      </div>

      <!-- Perforation desktop: vertical dashed line + notch circles -->
      <div
        class="relative hidden self-stretch sm:block w-0 my-4 border-l-2 border-dashed border-base-content/20
          before:content-[''] before:absolute before:-left-2.5 before:-top-4.75 before:h-4.5 before:w-4.5 before:rounded-full before:bg-base-100 before:border before:border-base-content/10
          after:content-[''] after:absolute after:-left-2.5 after:-bottom-4.75 after:h-4.5 after:w-4.5 after:rounded-full after:bg-base-100 after:border after:border-base-content/10"
      ></div>

      <!-- Perforation mobile: horizontal dashed line + notch circles -->
      <div
        class="relative h-0 mx-4 border-t-2 border-dashed border-base-content/20 sm:hidden
          before:content-[''] before:absolute before:-top-2.5 before:-left-4.75 before:h-4.5 before:w-4.5 before:rounded-full before:bg-base-100 before:border before:border-base-content/10
          after:content-[''] after:absolute after:-top-2.5 after:-right-4.75 after:h-4.5 after:w-4.5 after:rounded-full after:bg-base-100 after:border after:border-base-content/10"
      ></div>

      <!-- RIGHT (stub): QR code -->
      <div class="flex flex-col items-center justify-center gap-2 p-6 sm:w-48 sm:p-5">
        <div v-if="qrCode" class="flex flex-col items-center">
          <button
            type="button"
            @click="showQrModal = true"
            class="group/qr relative overflow-hidden rounded-md bg-white p-2 ring-1 ring-base-300 transition-all hover:ring-primary hover:scale-105 focus:outline-none focus:ring-2 focus:ring-primary"
            :aria-label="`Mostra QR code in fullscreen`"
          >
            <img
              :src="qrCode"
              :alt="`QR biglietto per ${purchase.eventName}`"
              class="h-28 w-28 object-contain"
            />
            <div
              class="absolute inset-0 flex items-center justify-center bg-black/0 transition-colors group-hover/qr:bg-black/30 rounded-md"
            >
              <svg
                class="h-7 w-7 text-white opacity-0 transition-opacity group-hover/qr:opacity-100"
                fill="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  d="M3 13h2v8H3zm4-8h2V3H7zm10 0h2V3h-2zM3 3v2h8V3zm10 10h8v-2h-8zm0 7h2v-8h-2zm8-17v2h2V3zm0 10v8h2v-8z"
                />
              </svg>
            </div>
          </button>
          <span class="mt-2 text-[10px] uppercase tracking-wider text-base-content/40">
            Clicca per ingrandire
          </span>
        </div>

        <div v-else-if="purchase.status === 'COMPLETED'" class="text-center">
          <div class="h-28 w-28 animate-pulse rounded-md bg-base-200"></div>
          <span class="mt-2 block text-[10px] uppercase tracking-wider text-base-content/40">
            In generazione…
          </span>
        </div>

        <div v-else class="text-center text-base-content/30">
          <svg class="h-16 w-16" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M12 9v2m0 4v2m0 4v2m0-12H7a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-5z"
            />
          </svg>
          <span class="text-xs">Non disponibile</span>
        </div>
      </div>
    </div>

    <!-- QR Fullscreen Modal -->
    <Teleport to="body">
      <Transition name="fade">
        <div
          v-if="showQrModal"
          class="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4"
          @click.self="showQrModal = false"
          @keydown.esc="showQrModal = false"
          tabindex="-1"
        >
          <div class="relative max-w-md w-full">
            <button
              type="button"
              @click="showQrModal = false"
              class="absolute -top-10 right-0 text-white hover:text-primary transition-colors focus:outline-none"
              aria-label="Chiudi"
            >
              <svg class="h-8 w-8" fill="currentColor" viewBox="0 0 24 24">
                <path
                  d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12 19 6.41z"
                />
              </svg>
            </button>

            <div class="rounded-lg bg-base-100 p-8 shadow-2xl">
              <h4 class="text-center font-bold text-base-content mb-1">
                {{ purchase.eventName }}
              </h4>
              <p class="text-center text-sm text-base-content/60 mb-6">
                {{ purchase.ticketTypeName }}
              </p>

              <div class="flex justify-center mb-6">
                <img
                  :src="qrCode || ''"
                  :alt="`QR biglietto per ${purchase.eventName}`"
                  class="h-80 w-80 object-contain"
                />
              </div>

              <dl class="space-y-2 border-t border-base-200 pt-4 text-sm text-base-content/70">
                <div class="flex justify-between">
                  <dt>Importo:</dt>
                  <dd class="font-bold text-primary">€{{ purchase.totalAmount }}</dd>
                </div>
                <div class="flex justify-between">
                  <dt>Quantità:</dt>
                  <dd>{{ purchase.quantity || 1 }}</dd>
                </div>
                <div class="flex justify-between">
                  <dt>Data:</dt>
                  <dd>{{ formatDateTime(purchase.paymentDate, 'date') }}</dd>
                </div>
              </dl>

              <button
                type="button"
                @click="showQrModal = false"
                class="btn btn-sm btn-primary mt-6 w-full"
              >
                Chiudi
              </button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </article>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
