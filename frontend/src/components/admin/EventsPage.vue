<script setup lang="ts">
import { PhPlus, PhPencilSimple, PhTrash, PhMusicNotes } from '@phosphor-icons/vue';
import DialogConfirm from '@ui/DialogConfirm.vue';
import DialogForm from '@ui/DialogForm.vue';
import { ref, reactive, onMounted } from 'vue';
import { useToast } from '@/composables/useToast';
import { eventsApi } from '@/services';
import type { EventResponse, ApiError } from '@/types';
import { formatDateTime } from '@/utils/formatters';

const items = ref<EventResponse[]>([]);
const loading = ref(false);
const saving = ref(false);
const editingId = ref<number | null>(null);
const deletingId = ref<number | null>(null);
const form = reactive({ name: '', date: '', description: '', imageUrl: '', publicationDate: '' });

const { show: showToast } = useToast();

const formDialog = ref<InstanceType<typeof DialogForm> | null>(null);
const deleteDialog = ref<InstanceType<typeof DialogConfirm> | null>(null);

async function load() {
  loading.value = true;
  try {
    items.value = await eventsApi.getAll();
  } catch {
    showToast('error', 'Errore nel caricamento degli eventi.');
  } finally {
    loading.value = false;
  }
}

onMounted(load);

function openCreate() {
  editingId.value = null;
  form.name = '';
  form.date = '';
  form.description = '';
  form.imageUrl = '';
  form.publicationDate = '';
  formDialog.value?.showModal();
}

function openEdit(item: EventResponse) {
  editingId.value = item.id;
  form.name = item.name;
  form.date = item.date;
  form.description = item.description ?? '';
  form.imageUrl = item.imageUrl ?? '';
  form.publicationDate = item.publicationDate ?? '';
  formDialog.value?.showModal();
}

async function save() {
  if (!form.name.trim() || !form.date) return;
  saving.value = true;
  try {
    const body = {
      name: form.name,
      date: form.date,
      description: form.description || undefined,
      imageUrl: form.imageUrl || undefined,
      publicationDate: form.publicationDate || undefined,
    };
    if (editingId.value !== null) {
      await eventsApi.update(editingId.value, body);
      showToast('success', 'Evento aggiornato.');
    } else {
      await eventsApi.create(body);
      showToast('success', 'Evento creato.');
    }
    formDialog.value?.close();
    await load();
  } catch (err) {
    const e = err as ApiError;
    showToast('error', e.fieldErrors?.join(', ') || e.message || 'Errore nel salvataggio.');
  } finally {
    saving.value = false;
  }
}

function confirmDelete(id: number) {
  deletingId.value = id;
  deleteDialog.value?.showModal();
}

async function deleteItem() {
  if (deletingId.value === null) return;
  try {
    await eventsApi.delete(deletingId.value);
    showToast('success', 'Evento eliminato.');
    deleteDialog.value?.close();
    await load();
  } catch {
    showToast('error', 'Errore nella eliminazione.');
  }
}
</script>

<template>
  <div>
    <div class="mb-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
      <div>
        <h2 class="text-3xl font-bold text-base-content">Eventi</h2>
        <p class="mt-1 text-base-content/60">Gestione eventi discoteca</p>
      </div>
      <button class="btn btn-block gap-2 btn-primary sm:btn-wide sm:btn-md" @click="openCreate">
        <PhPlus :size="16" />
        Nuovo evento
      </button>
    </div>

    <div v-if="loading" class="flex justify-center py-20">
      <span class="loading loading-lg loading-spinner text-primary"></span>
    </div>

    <div v-else class="card bg-base-100 shadow">
      <div class="card-body p-0">
        <div class="overflow-x-auto">
          <table class="table">
            <thead>
              <tr>
                <th>Nome</th>
                <th>Data evento</th>
                <th>Pubblicazione</th>
                <th>Descrizione</th>
                <th>Immagine</th>
                <th>Azioni</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="items.length === 0">
                <td colspan="6">
                  <div class="flex flex-col items-center gap-2 py-12 text-base-content/30">
                    <PhMusicNotes :size="40" />
                    <p class="text-sm">Nessun evento trovato.</p>
                  </div>
                </td>
              </tr>
              <tr v-for="item in items" :key="item.id" class="hover">
                <td class="font-semibold">{{ item.name }}</td>
                <td class="text-sm">{{ formatDateTime(item.date) }}</td>
                <td class="text-xs text-base-content/60">
                  {{ item.publicationDate ? formatDateTime(item.publicationDate) : '—' }}
                </td>
                <td class="max-w-xs truncate text-sm text-base-content/60">
                  {{ item.description ?? '—' }}
                </td>
                <td>
                  <a
                    v-if="item.imageUrl"
                    :href="item.imageUrl"
                    target="_blank"
                    class="link text-xs link-primary"
                  >
                    Link
                  </a>
                  <span v-else class="text-base-content/40">—</span>
                </td>
                <td>
                  <div class="flex gap-1">
                    <button class="btn gap-1 btn-outline btn-xs" @click="openEdit(item)">
                      <PhPencilSimple :size="12" />
                      Modifica
                    </button>
                    <button
                      class="btn gap-1 btn-outline btn-xs btn-error"
                      @click="confirmDelete(item.id)"
                    >
                      <PhTrash :size="12" />
                      Elimina
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Form Dialog -->
    <DialogForm
      ref="formDialog"
      :title="editingId !== null ? 'Modifica evento' : 'Nuovo evento'"
      :loading="saving"
      @submit="save"
      @cancel="formDialog?.close()"
    >
      <div class="form-control mb-3">
        <label class="label"><span class="label-text">Nome *</span></label>
        <input v-model="form.name" type="text" class="input-bordered input w-full" />
      </div>

      <div class="form-control mb-3">
        <label class="label"><span class="label-text">Data e ora *</span></label>
        <input v-model="form.date" type="datetime-local" class="input-bordered input w-full" />
      </div>

      <div class="form-control mb-3">
        <label class="label"><span class="label-text">Descrizione</span></label>
        <textarea
          v-model="form.description"
          class="textarea-bordered textarea w-full"
          rows="3"
        ></textarea>
      </div>

      <div class="form-control mb-4">
        <label class="label"><span class="label-text">URL immagine</span></label>
        <input v-model="form.imageUrl" type="url" class="input-bordered input w-full" />
      </div>

      <div class="form-control mb-4">
        <label class="label"><span class="label-text">Data pubblicazione</span></label>
        <input
          v-model="form.publicationDate"
          type="datetime-local"
          class="input-bordered input w-full"
        />
        <label class="label">
          <span class="label-text-alt text-base-content/40">Lascia vuoto per la data odierna</span>
        </label>
      </div>
    </DialogForm>

    <!-- Delete Confirm Dialog -->
    <DialogConfirm
      ref="deleteDialog"
      title="Conferma eliminazione"
      message="Questa azione non può essere annullata."
      confirm-label="Elimina"
      @confirm="deleteItem"
      @cancel="deleteDialog?.close()"
    />
  </div>
</template>
