<script setup lang="ts">
import { PhPlus, PhPencilSimple, PhTrash, PhUsers } from '@phosphor-icons/vue';
import DialogConfirm from '@ui/DialogConfirm.vue';
import DialogForm from '@ui/DialogForm.vue';
import { ref, reactive, onMounted } from 'vue';
import { useToast } from '@/composables/useToast';
import { usersApi } from '@/services';
import type { UserResponse, ApiError } from '@/types';
import { formatDateTime } from '@/utils/formatters';

const items = ref<UserResponse[]>([]);
const loading = ref(false);
const saving = ref(false);
const editingId = ref<number | null>(null);
const deletingId = ref<number | null>(null);
const form = reactive({ name: '', surname: '', username: '', email: '', password: '' });

const { show: showToast } = useToast();

const formDialog = ref<InstanceType<typeof DialogForm> | null>(null);
const deleteDialog = ref<InstanceType<typeof DialogConfirm> | null>(null);

async function load() {
  loading.value = true;
  try {
    items.value = await usersApi.getAll();
  } catch {
    showToast('error', 'Errore nel caricamento degli utenti.');
  } finally {
    loading.value = false;
  }
}

onMounted(load);

function openCreate() {
  editingId.value = null;
  form.name = '';
  form.surname = '';
  form.username = '';
  form.email = '';
  form.password = '';
  formDialog.value?.showModal();
}

function openEdit(item: UserResponse) {
  editingId.value = item.id;
  form.name = item.name;
  form.surname = item.surname;
  form.username = item.username;
  form.email = item.email;
  form.password = '';
  formDialog.value?.showModal();
}

async function save() {
  if (!form.name.trim() || !form.surname.trim() || !form.username.trim() || !form.email.trim())
    return;
  saving.value = true;
  try {
    const body = {
      name: form.name,
      surname: form.surname,
      username: form.username,
      email: form.email,
      password: form.password || undefined,
    };
    if (editingId.value !== null) {
      await usersApi.update(editingId.value, body);
      showToast('success', 'Utente aggiornato.');
    } else {
      await usersApi.create(body);
      showToast('success', 'Utente creato.');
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
    await usersApi.delete(deletingId.value);
    showToast('success', 'Utente eliminato.');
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
        <h2 class="text-3xl font-bold text-base-content">Utenti</h2>
        <p class="mt-1 text-base-content/60">Gestione utenti registrati</p>
      </div>
      <button class="btn btn-block gap-2 btn-primary sm:btn-wide sm:btn-md" @click="openCreate">
        <PhPlus :size="16" />
        Nuovo utente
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
                <th>Cognome</th>
                <th>Username</th>
                <th>Email</th>
                <th>Ruolo</th>
                <th>Registrato</th>
                <th>Azioni</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="items.length === 0">
                <td colspan="7">
                  <div class="flex flex-col items-center gap-2 py-12 text-base-content/30">
                    <PhUsers :size="40" />
                    <p class="text-sm">Nessun utente trovato.</p>
                  </div>
                </td>
              </tr>
              <tr v-for="item in items" :key="item.id" class="hover">
                <td class="font-semibold">{{ item.name }}</td>
                <td>{{ item.surname }}</td>
                <td>{{ item.username }}</td>
                <td class="text-sm text-base-content/80">{{ item.email }}</td>
                <td>
                  <span
                    :class="[
                      'badge badge-sm',
                      item.role === 'ADMIN' ? 'badge-primary' : 'badge-ghost',
                    ]"
                  >
                    {{ item.role }}
                  </span>
                </td>
                <td class="text-xs text-base-content/60">{{ formatDateTime(item.createdAt, 'date') }}</td>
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
      :title="editingId !== null ? 'Modifica utente' : 'Nuovo utente'"
      :loading="saving"
      @submit="save"
      @cancel="formDialog?.close()"
    >
      <div class="mb-3 grid grid-cols-2 gap-3">
        <div class="form-control">
          <label class="label"><span class="label-text">Nome *</span></label>
          <input v-model="form.name" type="text" class="input-bordered input w-full" />
        </div>
        <div class="form-control">
          <label class="label"><span class="label-text">Cognome *</span></label>
          <input v-model="form.surname" type="text" class="input-bordered input w-full" />
        </div>
      </div>

      <div class="form-control mb-3">
        <label class="label"><span class="label-text">Username *</span></label>
        <input v-model="form.username" type="text" class="input-bordered input w-full" />
      </div>

      <div class="form-control mb-3">
        <label class="label"><span class="label-text">Email *</span></label>
        <input v-model="form.email" type="email" class="input-bordered input w-full" />
      </div>

      <div class="form-control mb-4">
        <label class="label">
          <span class="label-text">Password{{ editingId === null ? ' *' : '' }}</span>
          <span v-if="editingId !== null" class="label-text-alt text-base-content/40">
            Lascia vuoto per non cambiare
          </span>
        </label>
        <input
          v-model="form.password"
          type="password"
          class="input-bordered input w-full"
          placeholder="Min. 8 caratteri"
        />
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
