<script setup lang="ts">
import {
  PhMusicNotes,
  PhUsers,
  PhTicket,
  PhCreditCard,
  PhClock,
  PhCheckCircle,
  PhTag,
} from '@phosphor-icons/vue';
import { onMounted, reactive } from 'vue';
import { eventsApi, usersApi, ticketsApi, ticketTypesApi, purchasesApi } from '@/services';
import type { PurchaseResponse } from '@/types';
import { formatDateTime } from '@/utils/formatters';
import { getStatusBadgeClass } from '@/utils/ui';

const stats = reactive({
  events: 0,
  users: 0,
  tickets: 0,
  ticketTypes: 0,
  purchases: 0,
  pendingPurchases: 0,
  completedPurchases: 0,
  loading: true,
  error: '',
});

const recentPurchases = reactive<PurchaseResponse[]>([]);

onMounted(async () => {
  try {
    const [events, users, tickets, ticketTypes, purchases] = await Promise.all([
      eventsApi.getAll(),
      usersApi.getAll(),
      ticketsApi.getAll(),
      ticketTypesApi.getAll(),
      purchasesApi.getAll(),
    ]);
    stats.events = events.length;
    stats.users = users.length;
    stats.tickets = tickets.length;
    stats.ticketTypes = ticketTypes.length;
    stats.purchases = purchases.length;
    stats.pendingPurchases = purchases.filter((p) => p.status === 'PENDING').length;
    stats.completedPurchases = purchases.filter((p) => p.status === 'COMPLETED').length;

    const sorted = [...purchases].sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime(),
    );
    recentPurchases.push(...sorted.slice(0, 5));
  } catch {
    stats.error = 'Errore nel caricamento dei dati. Verifica che il backend sia attivo.';
  } finally {
    stats.loading = false;
  }
});
</script>

<template>
  <div>
    <div class="mb-8">
      <h2 class="text-3xl font-bold text-base-content">Dashboard</h2>
      <p class="mt-1 text-base-content/60">Panoramica gestione discoteca</p>
    </div>

    <div v-if="stats.loading" class="flex justify-center py-20">
      <span class="loading loading-lg loading-spinner text-primary"></span>
    </div>

    <div v-else-if="stats.error" class="alert alert-error">
      <span>{{ stats.error }}</span>
    </div>

    <template v-else>
      <div class="mb-8 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="card border border-base-200 bg-base-100 shadow-sm">
          <div class="card-body flex-row items-center gap-4 p-5">
            <div
              class="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-primary/10"
            >
              <PhMusicNotes :size="24" class="text-primary" />
            </div>
            <div>
              <div class="text-xs font-medium tracking-wider text-base-content/50 uppercase">
                Eventi
              </div>
              <div class="text-2xl font-bold text-base-content">{{ stats.events }}</div>
            </div>
          </div>
        </div>
        <div class="card border border-base-200 bg-base-100 shadow-sm">
          <div class="card-body flex-row items-center gap-4 p-5">
            <div
              class="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-secondary/10"
            >
              <PhUsers :size="24" class="text-secondary" />
            </div>
            <div>
              <div class="text-xs font-medium tracking-wider text-base-content/50 uppercase">
                Utenti
              </div>
              <div class="text-2xl font-bold text-base-content">{{ stats.users }}</div>
            </div>
          </div>
        </div>
        <div class="card border border-base-200 bg-base-100 shadow-sm">
          <div class="card-body flex-row items-center gap-4 p-5">
            <div
              class="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-accent/10"
            >
              <PhTicket :size="24" class="text-accent" />
            </div>
            <div>
              <div class="text-xs font-medium tracking-wider text-base-content/50 uppercase">
                Biglietti
              </div>
              <div class="text-2xl font-bold text-base-content">{{ stats.tickets }}</div>
            </div>
          </div>
        </div>
        <div class="card border border-base-200 bg-base-100 shadow-sm">
          <div class="card-body flex-row items-center gap-4 p-5">
            <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-info/10">
              <PhCreditCard :size="24" class="text-info" />
            </div>
            <div>
              <div class="text-xs font-medium tracking-wider text-base-content/50 uppercase">
                Acquisti
              </div>
              <div class="text-2xl font-bold text-base-content">{{ stats.purchases }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="mb-8 flex flex-wrap gap-3">
        <div
          class="flex items-center gap-2 rounded-full border border-warning/30 bg-warning/10 px-4 py-2"
        >
          <PhClock :size="15" class="text-warning" />
          <span class="text-xs text-base-content/60">In attesa</span>
          <span class="text-sm font-bold text-warning">{{ stats.pendingPurchases }}</span>
        </div>
        <div
          class="flex items-center gap-2 rounded-full border border-success/30 bg-success/10 px-4 py-2"
        >
          <PhCheckCircle :size="15" class="text-success" />
          <span class="text-xs text-base-content/60">Completati</span>
          <span class="text-sm font-bold text-success">{{ stats.completedPurchases }}</span>
        </div>
        <div
          class="flex items-center gap-2 rounded-full border border-primary/30 bg-primary/10 px-4 py-2"
        >
          <PhTag :size="15" class="text-primary" />
          <span class="text-xs text-base-content/60">Tipi biglietto</span>
          <span class="text-sm font-bold text-primary">{{ stats.ticketTypes }}</span>
        </div>
      </div>

      <div class="card bg-base-100 shadow">
        <div class="card-body">
          <h3 class="mb-4 card-title text-base-content">Ultimi acquisti</h3>
          <div v-if="recentPurchases.length === 0" class="text-sm text-base-content/40">
            Nessun acquisto registrato.
          </div>
          <div v-else class="overflow-x-auto">
            <table class="table table-sm">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Utente</th>
                  <th>Ticket</th>
                  <th>Importo</th>
                  <th>Stato</th>
                  <th>Data</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="p in recentPurchases" :key="p.id">
                  <td class="font-mono text-xs">{{ p.id }}</td>
                  <td>{{ p.userEmail }}</td>
                  <td class="font-mono text-xs">#{{ p.ticketId }}</td>
                  <td>{{ p.totalAmount }} {{ p.currency }}</td>
                  <td>
                    <span :class="['badge badge-sm', getStatusBadgeClass(p.status)]">{{
                      p.status
                    }}</span>
                  </td>
                  <td class="text-xs text-base-content/60">{{ formatDateTime(p.createdAt, 'date') }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
