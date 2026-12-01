package br.com.rionegro.otimizacao.aplicacao;

import io.smallrye.config.ConfigMapping;
import java.time.Duration;
import java.time.ZoneId;

/** Parâmetros operacionais tipados (configuração externa, 12-factor). */
@ConfigMapping(prefix = "roteirizacao")
public interface ParametrosDeRoteirizacao {

    double depositoLatitude();

    double depositoLongitude();

    double velocidadeMediaKmH();

    Duration tempoPorParada();

    ZoneId fusoHorario();
}
