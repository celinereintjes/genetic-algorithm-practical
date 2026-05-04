package practicalga;

import java.util.Random;


public class PracticalGA {

    static final String TARGET = "HELLO WORLD";
    static char[] alphabet = new char[27];

    public static void main(String[] args) {
        int popSize = 200;
        double crossoverRate = 0.7;
        double mutationRate = 0.01; // per-gene
        int maxGenerations = 1000;
        for (char c = 'A'; c <= 'Z'; c++) {
            alphabet[c - 'A'] = c;
        }
        alphabet[26] = ' ';
        Random generator = new Random(System.currentTimeMillis());
        Individual[] population = new Individual[popSize];
        // we initialize the population with random characters
        for (int i = 0; i < popSize; i++) {
            char[] tempChromosome = new char[TARGET.length()];
            for (int j = 0; j < TARGET.length(); j++) {
                tempChromosome[j] = alphabet[generator.nextInt(alphabet.length)]; //choose a random letter in the alphabet
            }
            population[i] = new Individual(tempChromosome);
        }
        // Evaluate initial population
        evaluatePopulation(population);

        // simple GA loop (generational)
        int generation = 0;
        while (generation < maxGenerations) {
            // sort population by fitness (highest first)
            HeapSort.sort(population);

            double best = population[0].getFitness();
            double avg = averageFitness(population);
            System.out.printf("Gen %4d  best=%.4f  avg=%.4f  phenotype=%s\n", generation, best, avg, population[0].genoToPhenotype());

            if (best >= 1.0) {
                System.out.println("Solution found at generation " + generation);
                break;
            }

            // create next generation
            Individual[] next = new Individual[popSize];
            for (int i = 0; i < popSize; i += 2) {
                Individual parent1 = tournamentSelect(population, 3);
                Individual parent2 = tournamentSelect(population, 3);

                Individual child1 = parent1.clone();
                Individual child2 = parent2.clone();

                if (Math.random() < crossoverRate) {
                    Individual[] children = onePointCrossover(parent1, parent2);
                    child1 = children[0];
                    child2 = children[1];
                }

                mutate(child1, mutationRate);
                mutate(child2, mutationRate);

                evaluateFitness(child1);
                evaluateFitness(child2);

                next[i] = child1;
                if (i + 1 < popSize) next[i + 1] = child2;
            }

            population = next;
            generation++;
        }

        // final population
        HeapSort.sort(population);
        System.out.println("Final best: " + population[0].genoToPhenotype() + " fitness=" + population[0].getFitness()); }

   
    public static void evaluateFitness(Individual ind) {
        char[] chromosome = ind.getChromosome();
        int matches = 0;
        for (int i = 0; i < chromosome.length && i < TARGET.length(); i++) {
            if (chromosome[i] == TARGET.charAt(i)) {
                matches++;
            }
        }
        ind.setFitness((double) matches / (double) TARGET.length());
    }

    private static void evaluatePopulation(Individual[] pop) {
        for (Individual ind : pop) evaluateFitness(ind);
    }

    private static double averageFitness(Individual[] pop) {
        double s = 0;
        for (Individual ind : pop) s += ind.getFitness();
        return s / pop.length;
    }

    private static Individual tournamentSelect(Individual[] pop, int k) {
        int bestIdx = -1;
        double bestFit = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < k; i++) {
            int idx = (int) (Math.random() * pop.length);
            if (pop[idx].getFitness() > bestFit) {
                bestFit = pop[idx].getFitness();
                bestIdx = idx;
            }
        }
        return pop[bestIdx].clone();
    }

    private static Individual[] onePointCrossover(Individual a, Individual b) {
        char[] ca = a.getChromosome();
        char[] cb = b.getChromosome();
        int n = ca.length;
        int cut = 1 + (int) (Math.random() * (n - 1));
        char[] c1 = new char[n];
        char[] c2 = new char[n];
        for (int i = 0; i < n; i++) {
            if (i < cut) {
                c1[i] = ca[i]; c2[i] = cb[i];
            } else {
                c1[i] = cb[i]; c2[i] = ca[i];
            }
        }
        return new Individual[] { new Individual(c1), new Individual(c2) };
    }

    private static void mutate(Individual ind, double mutationRate) {
        char[] c = ind.getChromosome();
        for (int i = 0; i < c.length; i++) {
            if (Math.random() < mutationRate) {
                c[i] = alphabet[(int) (Math.random() * alphabet.length)];
            }
        }
        ind.setChromosome(c);
    }
}
