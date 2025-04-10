package com.libera.app.tax;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.utils.Base64Converter;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TaxService {

        private final TaxRepository repository;

        @PostConstruct
        public void saveAllTaxes() {
                if (repository.findAll().isEmpty()) {
                        repository.saveAll(Arrays.asList(
                                        Tax.builder().codigo("---").descricao(null).mencao("IVA - 14%").free(false)
                                                        .rate(14.0).norma(null).build(),
                                        Tax.builder().codigo("M00").descricao(null).mencao("Regime Simplificado")
                                                        .free(true).rate(null).norma(null).build(),
                                        Tax.builder().codigo("M02").descricao(null)
                                                        .mencao("Transmissão de bens e serviço não sujeita").free(true)
                                                        .rate(null)
                                                        .norma(null).build(),
                                        Tax.builder().codigo("M04").descricao(null).mencao("Regime de Exclusão")
                                                        .norma(null).build(),
                                        Tax.builder().codigo("M11").descricao(
                                                        "As transmissões de medicamentos destinados exclusivamente a fins terapêuticos e profilácticos.")
                                                        .mencao("Isento nos termos da alínea b) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M12").descricao(
                                                        "As transmissões de cadeiras de rodas e veículos semelhantes, accionados manualmente ou por motor, para portadores de deficiência, aparelhos, máquinas de escrever com caracteres braille, impressoras para caracteres braille e os artefactos que se destinam a ser utilizados por invisuais ou a corrigir a audição")
                                                        .mencao("Isento nos termos da alínea c) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M13").descricao(
                                                        "A transmissão de livros, incluindo em formato digita")
                                                        .mencao("Isento nos termos da alínea d) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M14").descricao(
                                                        "A locação de bens imóveis destinados a fins habitacionais, designadamente prédios urbanos, fracções autónomas destes ou terrenos para construção, com excepção das prestações de serviços de alojamento efectuadas no âmbito da actividade hoteleira ou de outras com funções análogas")
                                                        .mencao("Isento nos termos da alínea e) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M15")
                                                        .descricao("As operações sujeitas ao imposto de SISA, ainda que dele isentas")
                                                        .mencao("Isento nos termos da alínea f) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M16").descricao(
                                                        "AA exploração e a prática de jogos de fortuna ou azar e de diversão social, bem como as respectivas comissões e todas as operações relacionadas, quando as mesmas estejam sujeitas a Imposto Especial sobre o Jogos, nos termos da legislação aplicável")
                                                        .mencao("Isento nos termos da alínea g) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M17").descricao("O transporte colectivo de passageiros")
                                                        .mencao("Isento nos termos da alínea h) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M18").descricao(
                                                        "As operações de intermediação financeira, incluindo a locação financeira, exceptuando-se aquelas em que uma taxa, ou contraprestação, especifica e predeterminada é cobrada pelo serviço.")
                                                        .mencao("Isento nos termos da alínea i) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M19")
                                                        .descricao("O seguro de saúde, bem como a prestação de seguros e resseguros do ramo vida")
                                                        .mencao("Isento nos termos da alínea j) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M20")
                                                        .descricao("As transmissões de produtos petrolíferos conforme anexo II do presente código.")
                                                        .mencao("Isento nos termos da alínea k) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M21").descricao(
                                                        "As prestações de serviço que tenham por objecto o ensino, efectuadas por estabelecimentos integrados conforme definidos na Lei de Bases do Sistema de Educação e Ensino, bem como por estabelecimentos de Ensino Superior devidamente reconhecidos pelo Ministério de Tutela.")
                                                        .mencao("Isento nos termos da alínea l) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M22").descricao(
                                                        "As prestações de serviço médico sanitário, efectuadas por estabelecimentos hospitalares, clinicas, dispensários e similares")
                                                        .mencao("Isento nos termos da alínea m) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M23").descricao(
                                                        "O transporte de doentes ou feridos em ambulâncias ou outros veículos apropriados efectuados por organismos devidamente autorizados")
                                                        .mencao("Isento nos termos da alínea n) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M24").descricao(
                                                        "Os equipamentos médicos para o exercício da actividade dos estabelecimentos de saúde")
                                                        .mencao("Isento nos termos da alínea o) do nº1 do artigo 12.º do CIVA ")
                                                        .norma("Artigo 12.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M80").descricao(
                                                        "As importações definitivas de bens cuja transmissão no território nacional seja isenta de imposto")
                                                        .mencao("Isento nos termos da alínea a) do nº1 do artigo 14.º do CIVA ")
                                                        .norma("Artigo 14.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M81").descricao(
                                                        "As importações de ouro, moedas ou notas de banco, efectuadas pelo Banco Nacional de Angola")
                                                        .mencao("Isento nos termos da alínea b) do nº1 do artigo 14.º do CIVA ")
                                                        .norma("Artigo 14.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M82").descricao(
                                                        "A importação de bens destinados a ofertas para atenuar os efeitos das calamidades naturais, tais como cheias, tempestades, secas, ciclones, sismos, terramotos e outros de idêntica natureza, desde que devidamente autorizado pelo Titular do Poder Executivo")
                                                        .mencao("Isento nos termos da alínea c) do nº1 do artigo 14.º do CIVA ")
                                                        .norma("Artigo 14.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M83").descricao(
                                                        "A importação de mercadorias ou equipamentos destinadas exclusiva e directamente à execução das operações petrolíferas e mineiras nos termos da Lei que estabelece o Regime Aduaneiro do Sector Petrolífero e do Código Mineiro, respectivamente")
                                                        .mencao("Isento nos termos da alínea d) do nº1 do artigo 14.º do CIVA ")
                                                        .norma("Artigo 14.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M84").descricao(
                                                        "Importação de moeda estrangeira efectuada pelas instituições financeiras bancárias, nos termos definidos pelo Banco Nacional de Angola.")
                                                        .mencao("Isento nos termos da alínea e) do nº1 do artigo 14.º do CIVA ")
                                                        .norma("Artigo 14.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M85").descricao(
                                                        "No âmbito de tratados e acordos internacionais de que a República de Angola seja parte, nos termos previstos nesses tratados e acordos")
                                                        .mencao("Isento nos termos da alínea a) do nº2 do artigo 14.º do CIVA ")
                                                        .norma("Artigo 14.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M86").descricao(
                                                        "No âmbito de relações diplomáticas e consulares, quando a isenção resulte de tratados e acordos internacionais celebrados pela República de Angola")
                                                        .mencao("Isento nos termos da alínea b) do nº2 do artigo 14.º do CIVA ")
                                                        .norma("Artigo 14.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M30").descricao(
                                                        "As transmissões de bens expedidos ou transportados com destino ao estrangeiro pelo vendedor ou por um terceiro por conta deste")
                                                        .mencao("Isento nos termos da alínea a) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M31").descricao(
                                                        "As transmissões de bens de abastecimento postos a bordo das embarcações que efectuem navegação marítima em alto mar e que assegurem o transporte remunerado de passageiros ou o exercício de uma actividade comercial, industrial ou de pesca")
                                                        .mencao("Isento nos termos da alínea b) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M32").descricao(
                                                        "As transmissões de bens de abastecimento postos a bordo das aeronaves utilizadas por companhias de navegação aérea que se dediquem principalmente ao tráfego internacional e que assegurem o transporte remunerado de passageiros, ou o exercício de uma actividade comercial ou industrial")
                                                        .mencao("Isento nos termos da alínea c) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M33").descricao(
                                                        "As transmissões de bens de abastecimento postos a bordo das embarcações de salvamento, assistência marítima, pesca costeira e embarcações de guerra, quando deixem o país com destino a um porto ou ancoradouro situadono estrangeiro")
                                                        .mencao("Isento nos termos da alínea d) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M34").descricao(
                                                        "As transmissões, transformações, reparações, manutenção, frete e aluguer, incluindo a locação financeira, de embarcações e aeronaves afectas às companhias de navegação aérea e marítima que se dediquem principalmente ao tráfego internacional, assim como as transmissões de bens de abastecimento postos a bordo das mesmas e as prestações de serviços efectuadas com vista à satisfação das suas necessidades directas e da respectiva carga")
                                                        .mencao("Isento nos termos da alínea e) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M35").descricao(
                                                        "As transmissões de bens efectuadas no âmbito de relações diplomáticas e consulares cuja isenção resulte de acordos e convénios internacionais celebrados por Angola")
                                                        .mencao("Isento nos termos da alínea f) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M36").descricao(
                                                        "As transmissões de bens destinados a organismos internacionais reconhecidos por Angola ou a membros dos mesmos organismos, nos limites e com as condições fixadas em acordos e convénios internacionais celebrados por Angola")
                                                        .mencao("Isento nos termos da alínea g) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M37").descricao(
                                                        "As transmissões de bens efectuadas no âmbito de tratados e acordos internacionais de que a República de Angola seja parte, quando a isenção resulte desses mesmos tratados e acordos")
                                                        .mencao("Isento nos termos da alínea h) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M38")
                                                        .descricao("O transporte de pessoas provenientes ou com destino ao estrangeiro")
                                                        .mencao("Isento nos termos da alínea i) do artigo 15.º do CIVA ")
                                                        .norma("Artigo 15.º do CIVA").free(true).rate(null).build(),
                                        Tax.builder().codigo("M90").descricao(
                                                        "As importações de bens que, sob controlo aduaneiro e de acordo com as disposições aduaneiras especificamente aplicáveis, sejam postas nos regimes de zona franca, que sejam introduzidos em armazéns de regimes aduaneiros ou lojas francas, enquanto permanecerem sob tais regimes")
                                                        .mencao("Isento nos termos da alinea a) do nº1 do artigo 16.º")
                                                        .norma("Artigo 16.º do CIVA").free(true).rate(null)
                                                        .build(),
                                        Tax.builder().codigo("M91").descricao(
                                                        "As transmissões de bens que sejam expedidos ou transportados para as zonas ou depósitos mencionados na alínea anterior, bem como as prestações de serviços directamente conexas com tais transmissões")
                                                        .mencao("Isento nos termos da alinea b) do nº1 do artigo 16.º")
                                                        .norma("Artigo 16.º do CIVA").free(true).rate(null)
                                                        .build(),
                                        Tax.builder().codigo("M92").descricao(
                                                        "As transmissões de bens que se efectuem nos regimes a que se refere a alínea a), assim como as prestações de serviços directamente conexas com tais transmissões, enquanto os bens permanecerem naquelas situações")
                                                        .mencao("Isento nos termos da alinea c) do nº1 do artigo 16.º")
                                                        .norma("Artigo 16.º do CIVA").free(true).rate(null)
                                                        .build(),
                                        Tax.builder().codigo("M93").descricao(
                                                        "As transmissões de bens que se efectuem nos regimes a que se refere a alínea a), assim como as prestações de serviços directamente conexas com tais transmissões, enquanto os bens permanecerem naquelas situações")
                                                        .mencao("Isento nos termos da alinea c) do nº1 do artigo 16.º")
                                                        .norma("Artigo 16.º do CIVA").free(true).rate(null)
                                                        .build(),
                                        Tax.builder().codigo("M94").descricao(
                                                        "As transmissões de bens que se efectuem nos regimes a que se refere a alínea a), assim como as prestações de serviços directamente conexas com tais transmissões, enquanto os bens permanecerem naquelas situações")
                                                        .mencao("Isento nos termos da alinea c) do nº1 do artigo 16.º")
                                                        .norma("Artigo 16.º do CIVA").free(true).rate(null)
                                                        .build(),
                                        Tax.builder().codigo("---").descricao(null).mencao("IVA - 7%").norma(null)
                                                        .free(false).rate(7.0).build(),
                                        Tax.builder().codigo("---").descricao(null).mencao("IVA - 5%").norma(null)
                                                        .free(false).rate(5.0).build()));
                }
        }

        public List<TaxResponse> findAllTaxes() {
                return repository.findAll().stream()
                                .map(tax -> TaxResponse.builder().id(Base64Converter.numberToBase64(tax.getId()))
                                                .codigo(tax.getCodigo()).mencao(tax.getMencao()).norma(tax.getNorma())
                                                .descricao(tax.getDescricao()).free(tax.isFree()).rate(tax.getRate())
                                                .build())
                                .toList();
        }
}
