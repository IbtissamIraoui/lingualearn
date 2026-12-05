package com.example.lingualearn.repository;

import com.example.lingualearn.BuildConfig;
import com.example.lingualearn.OllamaApi;
import com.example.lingualearn.OllamaRequest;
import com.example.lingualearn.OllamaResponse;
import com.example.lingualearn.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Point d'accès unique au serveur Ollama : les écrans ne manipulent ni Retrofit ni le nom du modèle. */
public class OllamaRepository {

    public interface Listener {
        void onSuccess(String text);
        void onError(String message);
    }

    private final OllamaApi api = RetrofitClient.getClient().create(OllamaApi.class);

    /** Les callbacks sont appelés sur le thread principal. */
    public void generate(String prompt, Listener listener) {
        api.generate(new OllamaRequest(BuildConfig.OLLAMA_MODEL, prompt, false))
                .enqueue(new Callback<OllamaResponse>() {
                    @Override
                    public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                        OllamaResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.getResponse() != null) {
                            listener.onSuccess(body.getResponse());
                        } else {
                            listener.onError("HTTP " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<OllamaResponse> call, Throwable t) {
                        listener.onError(t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName());
                    }
                });
    }
}
