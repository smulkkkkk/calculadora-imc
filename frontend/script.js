const API_URL = "http://localhost:8080/api/calcular";

const form             = document.getElementById("formImc");
const btnTexto         = document.getElementById("btnTexto");
const btnLoader        = document.getElementById("btnLoader");
const btnCalcular      = document.getElementById("btnCalcular");
const resultadoDiv     = document.getElementById("resultado");
const resultadoCard    = document.getElementById("resultadoCard");
const imcValorEl       = document.getElementById("imcValor");
const imcClassEl       = document.getElementById("imcClassificacao");
const imcPonteiro      = document.getElementById("imcPonteiro");
const erroDiv          = document.getElementById("erro");

form.addEventListener("submit", async (e) => {
  e.preventDefault();

  const pesoInput   = document.getElementById("peso");
  const alturaInput = document.getElementById("altura");

  const peso   = parseFloat(pesoInput.value);
  const alturaCm = parseFloat(alturaInput.value);
  const altura = alturaCm / 100;

  esconderResultado();
  esconderErro();
  setCarregando(true);

  try {
    const url = `${API_URL}?peso=${peso}&altura=${altura}`;
    const response = await fetch(url);
    const data = await response.json();

    if (!response.ok || data.erro) {
      mostrarErro(data.erro || "Erro ao calcular o IMC.");
      return;
    }

    mostrarResultado(data);
  } catch (_) {
    mostrarErro(
      "Não foi possível conectar ao servidor Java.\n" +
      "Verifique se o servidor está rodando na porta 8080."
    );
  } finally {
    setCarregando(false);
  }
});

function mostrarResultado(data) {
  imcValorEl.textContent = data.imc.toFixed(2).replace(".", ",");
  imcClassEl.textContent = data.classificacao;

  resultadoCard.className = `resultado-card ${data.categoria}`;

  const pct = imcParaPorcentagem(data.imc);
  imcPonteiro.style.left = `${pct}%`;

  resultadoDiv.classList.remove("hidden");
}

function imcParaPorcentagem(imc) {
  const min = 15;
  const max = 45;
  const clamped = Math.max(min, Math.min(max, imc));
  return ((clamped - min) / (max - min)) * 100;
}

function mostrarErro(msg) {
  erroDiv.textContent = msg;
  erroDiv.classList.remove("hidden");
}

function esconderResultado() {
  resultadoDiv.classList.add("hidden");
}

function esconderErro() {
  erroDiv.classList.add("hidden");
}

function setCarregando(ativo) {
  btnCalcular.disabled = ativo;
  btnTexto.classList.toggle("hidden", ativo);
  btnLoader.classList.toggle("hidden", !ativo);
}
